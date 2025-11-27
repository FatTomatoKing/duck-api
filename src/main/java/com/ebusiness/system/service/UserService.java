package com.ebusiness.system.service;

import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.ebusiness.business.merchant.service.MerchantTypeConfigService;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.cache.CacheWrapper;
import com.ebusiness.config.base.properties.BaseProperties;
import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import com.ebusiness.event.SysUserUpdateEvent;
import com.ebusiness.mp.mysql.merchant.entity.MerchantTypeConfigEntity;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.mvc.authentication.LoginUser;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.ebusiness.rouyi.constants.UserConstants;
import com.ebusiness.rouyi.entity.SysUser;
import com.ebusiness.rouyi.mapper.SysUserMapper;
import com.ebusiness.util.TokenUtils;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author suyh
 * @since 2024-08-31
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final Random RANDOM = new Random();
    private final GoogleAuthenticator googleAuthenticator;

    private final ApplicationContext context;
    private final BaseProperties baseProperties;
    private final PasswordEncoder passwordEncoder;

    private final SysUserMapper userMapper;

    private final MerchantTypeConfigService merchantTypeConfigService;
    private final MerchantService merchantService;

    // 每个用户一把双重检测锁
    private final Map<Long, ReentrantLock> userDclLock = new ConcurrentHashMap<>();
    private final Cache<Long, CacheWrapper<SysUser>> cacheSysUser
            = Caffeine.newBuilder().expireAfterWrite(10, TimeUnit.MINUTES)
            .initialCapacity(128).build();

    @EventListener(SysUserUpdateEvent.class)
    public void sysUserChangeEvent(SysUserUpdateEvent event) {
        Long userId = event.getUserId();
        if (userId == null) {
            SysUser sysUser = event.getSysUser();
            if (sysUser != null) {
                userId = sysUser.getId();
            }

            if (userId == null) {
                log.warn("{} no user id", SysUserUpdateEvent.class.getSimpleName());
                return;
            }
        }

        assert userId != null;

        cacheSysUser.invalidate(userId);
    }

    private int generateTokenId() {
        return RANDOM.nextInt(Integer.MAX_VALUE);
    }

    public String login(@NonNull String username, @NonNull String password, @NonNull Integer code) {
        SysUser historyEntity = userMapper.selectByUni(username);
        if (historyEntity == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_BAD_CREDENTIALS);
        }

        validUser2Fa(historyEntity.getTwoFactorAuthKey(), code);

        String sourcePassword = password + historyEntity.getSalt();
        boolean matchFlag = passwordEncoder.matches(sourcePassword, historyEntity.getPassword());
        if (!matchFlag) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_BAD_CREDENTIALS);
        }

        String status = historyEntity.getStatus();
        if (status == null || !status.trim().equals(UserConstants.NORMAL)) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_USER_DISABLED);
        }

        int tokenId = generateTokenId();
        resetLoginTokenId(historyEntity.getId(), tokenId);

        Map<String, Object> claims = new HashMap<>();
        claims.put(TokenUtils.USER_ID_KEY, historyEntity.getId());
        return TokenUtils.createToken(claims, tokenId, username, baseProperties.getTokenSeconds());
    }

    private void resetLoginTokenId(long userId, int tokenId) {
        SysUser updateUserEntity = new SysUser();
        updateUserEntity.setId(userId);
        updateUserEntity.setTokenId(tokenId);
        userMapper.updateUser(updateUserEntity);

        SysUserUpdateEvent event = new SysUserUpdateEvent(userId, null);
        context.publishEvent(event);
    }

    public void logout(LoginUser loginUser) {
        if (loginUser == null) {
            return;
        }

        int tokenId = generateTokenId();
        resetLoginTokenId(loginUser.getId(), tokenId);
    }

    @DSTransactional
    public int createUser(SysUser sysUser) {
        SysUser historyEntity = userMapper.selectByUni(sysUser.getUsername());
        if (historyEntity != null) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_EXISTS, sysUser.getUsername());
        }

        String password = sysUser.getPassword();
        String salt = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 32);

        String sourcePassword = password + salt;
        String ciphertextPwd = passwordEncoder.encode(sourcePassword);

        String twoFactorAuthkey = googleAuthenticator.createCredentials().getKey();

        sysUser.setPassword(ciphertextPwd);
        sysUser.setSalt(salt);
        sysUser.setTwoFactorAuthKey(twoFactorAuthkey);

        return userMapper.insertUser(sysUser);
    }

    private void validUser2Fa(String twoFactorAuthKey, Integer codeFa) {
        if (!baseProperties.getCaptcha().isTwoFactorAuthEnabled()) {
            return;
        }

        boolean isCodeValid = googleAuthenticator.authorize(twoFactorAuthKey, codeFa);
        if (!isCodeValid) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_LOGIN_CAPTCHA_ERROR);
        }
    }

    public SysUser obtainUserById(Long userId) {
        if (userId == null) {
            return null;
        }

        CacheWrapper<SysUser> wrapperUser = cacheSysUser.getIfPresent(userId);
        if (wrapperUser == null) {
            ReentrantLock lock = userDclLock.computeIfAbsent(userId, (id) -> new ReentrantLock());
            lock.lock();
            try {
                wrapperUser = cacheSysUser.getIfPresent(userId);
                if (wrapperUser == null) {
                    SysUser sysUser = userMapper.selectUserById(userId);
                    wrapperUser = new CacheWrapper<>();
                    wrapperUser.setData(sysUser);
                    populationMerchantInfo(sysUser);
                    cacheSysUser.put(userId, wrapperUser);
                }
            } finally {
                lock.unlock();
            }
        }

        return wrapperUser.getData();
    }

    private void populationMerchantInfo(SysUser sysUser) {
        if (sysUser == null) {
            return;
        }

        String merchantId = sysUser.getMerchantId();
        if (!StringUtils.hasText(merchantId)) {
            return;
        }

        MerchantEntity merchantEntity = merchantService.queryMerchantByMerchantId(merchantId, EnableStatusEnums.ENABLE);
        if (merchantEntity != null) {
            sysUser.setMerchantName(merchantEntity.getMerchantName());
        }
        MerchantTypeConfigEntity merchantTypeConfigEntity = merchantTypeConfigService.selectEntityByMerchantId(
                merchantId, EnableStatusEnums.ENABLE, MerchantTypeConfigEntity::getMerchantType);
        if (merchantTypeConfigEntity != null) {
            MerchantTypeEnums merchantType = merchantTypeConfigEntity.getMerchantType();
            sysUser.setMerchantType(merchantType);
        }
    }

    @DSTransactional
    public void updateUserPwd(@NonNull Long userId, @NonNull String password) {
        SysUser historyEntity = userMapper.selectUserById(userId);
        if (historyEntity == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_NOT_EXISTS);
        }

        String salt = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 32);
        String ciphertextPwd = passwordEncoder.encode(password + salt);

        int tokenId = generateTokenId();

        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(ciphertextPwd);
        user.setSalt(salt);
        user.setTokenId(tokenId);   // 重置tokenId ，使得用户直接被T 下线

        userMapper.updateUser(user);

        SysUserUpdateEvent event = new SysUserUpdateEvent(userId, null);
        context.publishEvent(event);
    }

    @DSTransactional
    public String resetTwoFactorAuthKey(@NonNull Long id) {
        SysUser historyEntity = userMapper.selectUserById(id);
        if (historyEntity == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_NOT_EXISTS);
        }

        String twoFactorAuthkey = googleAuthenticator.createCredentials().getKey();

        SysUser updateEntity = new SysUser();
        updateEntity.setId(id).setTwoFactorAuthKey(twoFactorAuthkey);

        userMapper.updateUser(updateEntity);

        SysUserUpdateEvent event = new SysUserUpdateEvent(id, null);
        context.publishEvent(event);

        return twoFactorAuthkey;
    }

    @DSTransactional
    public void updatePwdByOldValue(
            @NonNull Long userId, @NonNull String oldPassword, @NonNull String newPassword) {
        SysUser historyEntity = userMapper.selectUserById(userId);
        if (historyEntity == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_NOT_EXISTS);
        }

        String sourcePassword = oldPassword + historyEntity.getSalt();
        boolean matchFlag = passwordEncoder.matches(sourcePassword, historyEntity.getPassword());
        if (!matchFlag) {
            throw ExceptionUtil.business(ErrorCodeConstants.USER_OLD_PASSWORD_NOT_MATCH);
        }

        updateUserPwd(userId, newPassword);
    }
}
