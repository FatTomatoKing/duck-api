package com.ebusiness.business.merchant.service;

import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.constant.enums.BotTypeEnums;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.TgTokenStatusEnums;
import com.ebusiness.event.MerchantBotChangeEvent;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotsConfigEntity;
import com.ebusiness.mp.mysql.merchant.mapper.MerchantBotsConfigMapper;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.request.GetMe;
import com.pengrad.telegrambot.response.GetMeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;

/**
 * @author zard
 * @since 2025/7/18
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MerchantBotsConfigService {
    private final MerchantBotsConfigMapper merchantBotsConfigMapper;
    private final ApplicationContext applicationContext;

    /**
     * 应用启动时初始化机器人配置
     */
    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        try {
            MerchantBotsConfigEntity svipBotsConfigEntity = selectBotConfigByType(BotTypeEnums.MERCHANT);
            if (isValidBotConfig(svipBotsConfigEntity)) {
                log.info("Found valid order bot configuration on application startup, starting bot, username: {}", svipBotsConfigEntity.getUserName());
                publishBotChangeEvent(svipBotsConfigEntity.getId());
            } else {
                log.info("No valid order bot configuration found on application startup, skipping bot initialization");
            }
        } catch (Exception e) {
            log.error("Failed to initialize order bot on application startup: {}", e.getMessage(), e);
        }
    }

    public MerchantBotsConfigEntity selectBotConfigByType(BotTypeEnums botType) {
        return merchantBotsConfigMapper.selectOrderBotConfig(botType);
    }

    /**
     * 保存机器人配置
     */
    public void save(MerchantBotsConfigEntity entity) {
        MerchantBotsConfigEntity historyBotsConfigEntity = selectBotConfigByType(BotTypeEnums.MERCHANT);

        // Validate and populate bot information
        populateBotInfo(entity);
        entity.setEnable(EnableStatusEnums.ENABLE);

        Date now = new Date();
        Long savedId;

        if (historyBotsConfigEntity == null) {
            // Insert new record
            entity.setType(BotTypeEnums.MERCHANT);
            entity.setCreated(now).setUpdated(now);
            merchantBotsConfigMapper.insert(entity);
            savedId = entity.getId();
            log.info("Successfully created order bot configuration, username: {}", entity.getUserName());
        } else {
            // Update existing record
            entity.setId(historyBotsConfigEntity.getId());
            entity.setCreated(historyBotsConfigEntity.getCreated());
            entity.setUpdated(now);
            merchantBotsConfigMapper.updateById(entity);
            savedId = entity.getId();
            log.info("Successfully updated order bot configuration, username: {}", entity.getUserName());
        }

        // Send event to restart bot after successful save
        publishBotChangeEvent(savedId);
    }
    


    /**
     * 检查机器人配置是否有效
     */
    private boolean isValidBotConfig(MerchantBotsConfigEntity entity) {
        return entity != null
                && StringUtils.hasText(entity.getToken())
                && StringUtils.hasText(entity.getUserName())
                && EnableStatusEnums.ENABLE == entity.getEnable()
                && TgTokenStatusEnums.VALID == entity.getTokenStatus();
    }
    


    /**
     * 根据Token获取机器人信息并更新实体
     */
    private void populateBotInfo(MerchantBotsConfigEntity entity) {
        String token = entity.getToken();

        try {
            TelegramBot telegramBot = new TelegramBot(token);
            GetMeResponse tgBotInfo = telegramBot.execute(new GetMe());
            User user = tgBotInfo.user();

            if (!tgBotInfo.isOk() || user == null) {
                log.error("Token authentication failed, errorCode: {}, description:{}", tgBotInfo.errorCode(), tgBotInfo.description());
                throw ExceptionUtil.business(ErrorCodeConstants.ORDER_BOT_TOKEN_INVALID, token);
            }
            
            // 填充机器人信息
            String nickName = buildNickName(user);
            entity.setNickName(nickName);
            entity.setUserName(user.username());
            entity.setTokenStatus(TgTokenStatusEnums.VALID);

            log.info("Successfully verified bot token, username: {}, nickname: {}", user.username(), nickName);
        } catch (Exception e) {
            log.error("Exception occurred while verifying bot token: {}", e.getMessage(), e);
            throw ExceptionUtil.business(ErrorCodeConstants.ORDER_BOT_TOKEN_INVALID, token);
        }
    }

    /**
     * 构建机器人昵称
     */
    private String buildNickName(User user) {
        String nickName = user.firstName();
        if (StringUtils.hasText(user.lastName())) {
            nickName = nickName + " " + user.lastName();
        }
        return nickName;
    }

    /**
     * 发送机器人配置变更事件
     */
    private void publishBotChangeEvent(Long id) {
        MerchantBotChangeEvent event = new MerchantBotChangeEvent(id);
        applicationContext.publishEvent(event);
    }

    public MerchantBotsConfigEntity selectById(Long id) {
        return merchantBotsConfigMapper.selectById(id);
    }
}
