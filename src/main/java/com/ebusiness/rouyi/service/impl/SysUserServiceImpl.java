package com.ebusiness.rouyi.service.impl;

import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.ebusiness.business.merchant.service.MerchantTypeConfigService;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.event.SysUserUpdateEvent;
import com.ebusiness.mp.mysql.merchant.entity.MerchantTypeConfigEntity;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.rouyi.constants.UserConstants;
import com.ebusiness.rouyi.entity.SysUser;
import com.ebusiness.rouyi.entity.SysUserRole;
import com.ebusiness.rouyi.mapper.SysUserMapper;
import com.ebusiness.rouyi.mapper.SysUserRoleMapper;
import com.ebusiness.rouyi.service.ISysUserService;
import com.ebusiness.rouyi.util.RuoyiStringUtils;
import com.ebusiness.system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户 业务层处理
 * 
 * @author ruoyi
 */
@Service
@Slf4j
public class SysUserServiceImpl implements ISysUserService
{
    @Resource
    private ApplicationContext context;

    @Resource
    private UserService customUserService;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    protected Validator validator;

    @Resource
    protected MerchantTypeConfigService merchantTypeConfigService;

    @Resource
    protected MerchantService merchantService;

    /**
     * 根据条件分页查询用户列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
//    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUserList(SysUser user)
    {
        List<SysUser> userList = userMapper.selectUserList(user);
        userMerchantType(userList);
        userMerchantName(userList);
        return userList;
    }

    private void userMerchantType(List<SysUser> userList) {
        if (userList == null || userList.isEmpty()) {
            return;
        }

        Set<String> merchantIds = new HashSet<>();
        for (SysUser sysUser : userList) {
            String merchantId = sysUser.getMerchantId();
            if (StringUtils.hasText(merchantId)) {
                merchantIds.add(merchantId);
            }
        }
        if (merchantIds.isEmpty()) {
            return;
        }

        List<MerchantTypeConfigEntity> merchantTypeConfigEntities = merchantTypeConfigService.selectEntitiesByMerchantIds(
                merchantIds, null, MerchantTypeConfigEntity::getMerchantId, MerchantTypeConfigEntity::getMerchantType);
        if (merchantTypeConfigEntities == null || merchantTypeConfigEntities.isEmpty()) {
            return;
        }

        for (SysUser sysUser : userList) {
            String merchantId = sysUser.getMerchantId();
            if (StringUtils.hasText(merchantId)) {
                for (MerchantTypeConfigEntity merchantTypeConfigEntity : merchantTypeConfigEntities) {
                    if (merchantId.equals(merchantTypeConfigEntity.getMerchantId())) {
                        sysUser.setMerchantType(merchantTypeConfigEntity.getMerchantType());
                        break;
                    }
                }
            }
        }

    }

    private void userMerchantName(List<SysUser> userList) {
        if (userList == null || userList.isEmpty()) {
            return;
        }

        Set<String> merchantIds = new HashSet<>();
        for (SysUser sysUser : userList) {
            String merchantId = sysUser.getMerchantId();
            if (StringUtils.hasText(merchantId)) {
                merchantIds.add(merchantId);
            }
        }
        if (merchantIds.isEmpty()) {
            return;
        }

        List<MerchantEntity> merchantEntities = merchantService.selectEntitiesByMerchantIds(
                merchantIds, null, MerchantEntity::getMerchantId, MerchantEntity::getMerchantName);
        if (merchantEntities == null || merchantEntities.isEmpty()) {
            return;
        }

        for (SysUser sysUser : userList) {
            String merchantId = sysUser.getMerchantId();
            if (StringUtils.hasText(merchantId)) {
                for (MerchantEntity merchantEntity : merchantEntities) {
                    if (merchantId.equals(merchantEntity.getMerchantId())) {
                        sysUser.setMerchantName(merchantEntity.getMerchantName());
                        break;
                    }
                }
            }
        }
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
//    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectAllocatedList(SysUser user)
    {
        return userMapper.selectAllocatedList(user);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
//    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUnallocatedList(SysUser user)
    {
        return userMapper.selectUnallocatedList(user);
    }

    /**
     * 通过用户ID查询用户
     * 
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserById(Long userId)
    {
        SysUser sysUser = userMapper.selectUserById(userId);
        if (sysUser == null) {
            return null;
        }

        List<SysUser> sysUsers = Collections.singletonList(sysUser);
        userMerchantType(sysUsers);
        userMerchantName(sysUsers);

        return sysUser;
    }

    /**
     * 校验用户名称是否唯一
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(SysUser user)
    {
        Long userId = RuoyiStringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkUserNameUnique(user.getUsername());
        if (RuoyiStringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkPhoneUnique(SysUser user)
    {
        Long userId = RuoyiStringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (RuoyiStringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkEmailUnique(SysUser user)
    {
        Long userId = RuoyiStringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkEmailUnique(user.getEmail());
        if (RuoyiStringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 新增保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @DSTransactional
    public int insertUser(SysUser user)
    {
        // 新增用户信息
        int rows = customUserService.createUser(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }

    /**
     * 修改保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @DSTransactional
    public int updateUser(SysUser user)
    {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        int res = userMapper.updateUser(user);
        SysUserUpdateEvent event = new SysUserUpdateEvent(userId, null);
        context.publishEvent(event);
        return res;
    }

    /**
     * 用户授权角色
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    @Override
    @DSTransactional
    public void insertUserAuth(Long userId, Long[] roleIds)
    {
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);
    }

    /**
     * 修改用户状态
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(SysUser user)
    {
        int res = userMapper.updateUser(user);
        SysUserUpdateEvent event = new SysUserUpdateEvent(user.getId(), null);
        context.publishEvent(event);
        return res;
    }

    /**
     * 新增用户角色信息
     * 
     * @param user 用户对象
     */
    public void insertUserRole(SysUser user)
    {
        this.insertUserRole(user.getUserId(), user.getRoleIds());
    }

    /**
     * 新增用户角色信息
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds)
    {
        if (RuoyiStringUtils.isNotEmpty(roleIds))
        {
            // 新增用户与角色管理
            List<SysUserRole> list = new ArrayList<SysUserRole>(roleIds.length);
            for (Long roleId : roleIds)
            {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                list.add(ur);
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @DSTransactional
    public int deleteUserByIds(Long[] userIds)
    {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        int res = userMapper.deleteUserByIds(userIds);
        for (Long userId : userIds) {
            SysUserUpdateEvent event = new SysUserUpdateEvent(userId, null);
            context.publishEvent(event);
        }

        return res;
    }
}
