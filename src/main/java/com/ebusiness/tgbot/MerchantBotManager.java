package com.ebusiness.tgbot;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ebusiness.business.merchant.service.MerchantBotsConfigService;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.event.MerchantBotChangeEvent;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotsConfigEntity;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.DeleteWebhook;
import com.pengrad.telegrambot.utility.BotUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Telegram Bot 管理组件
 * 负责监听 Bot 配置变化事件，动态启停 Bot 实例
 * 实现 UpdatesListener 接口，处理 Telegram 服务器推送的消息更新
 * 
 * @author zard
 * @since 2025/11/25
 */
@Slf4j
//@Component
@RequiredArgsConstructor
public class MerchantBotManager implements UpdatesListener {
    private final MessageHandler messageHandler;
    private final MerchantBotCommandRegister merchantBotCommandRegister;
    private final MerchantBotsConfigService merchantBotsConfigService;

    /** 当前运行的 Bot 实例 */
    private TelegramBot workingTgBot;

    /**
     * 处理 Bot 配置变更事件
     * 当数据库中的 Bot 配置发生变化时触发
     * 1. 检查配置是否有效
     * 2. 如果配置被禁用，则停止 Bot
     * 3. 如果配置有效，则重启 Bot
     * 
     * @param event Bot 配置变更事件
     */
    @EventListener(MerchantBotChangeEvent.class)
    public void handleBotConfigChange(MerchantBotChangeEvent event) {
        Long configId = event.getId();
        
        // 从数据库加载最新配置
        MerchantBotsConfigEntity config = merchantBotsConfigService.selectById(configId);
        if (config == null) {
            log.error("接收到Bot配置变更事件，但数据库中未找到对应配置，configId: {}", configId);
            return;
        }

        // 如果配置被禁用，停止 Bot
        if (EnableStatusEnums.DISABLE.equals(config.getEnable())) {
            log.info("Bot配置已禁用，停止Bot运行，userName: {}", config.getUserName());
            stopBot();
            return;
        }

        // 验证配置完整性
        if (!isValidBotConfig(config)) {
            log.error("Bot配置不完整（缺少token或userName），无法启动，configId: {}", configId);
            return;
        }

        log.info("接收到Bot配置变更事件，准备重启Bot，userName: {}", config.getUserName());
        
        // 先停止旧的 Bot，再启动新的
        stopBot();
        startBot(config);
    }
    
    /**
     * 验证 Bot 配置是否有效
     * 
     * @param config Bot 配置
     * @return true 如果配置有效
     */
    private boolean isValidBotConfig(MerchantBotsConfigEntity config) {
        return StringUtils.hasText(config.getToken()) && 
               StringUtils.hasText(config.getUserName());
    }

    /**
     * 处理 Telegram 服务器推送的消息更新
     * UpdatesListener 接口的实现方法
     * 遍历所有更新并交给 MessageHandler 处理
     * 
     * @param updates 消息更新列表
     * @return CONFIRMED_UPDATES_ALL 表示所有更新已确认接收
     */
    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            try {
                MDC.put(CommunityConstants.TRACE_ID, IdWorker.getId() + "");
                log.info("收到Telegram更新消息: {}", BotUtils.toJson(update));
                messageHandler.processUpdateMessage(update, workingTgBot);
            } catch (Exception e) {
                log.error("处理消息更新失败，updateId: {}", update.updateId(), e);
            } finally {
                MDC.remove(CommunityConstants.TRACE_ID);
            }
        }
        return CONFIRMED_UPDATES_ALL;
    }

    /**
     * 停止当前运行的 Bot
     * 移除消息更新监听器，释放资源
     */
    private void stopBot() {
        if (workingTgBot == null) {
            log.debug("Bot未运行，无需停止");
            return;
        }
        
        try {
            workingTgBot.removeGetUpdatesListener();
            log.info("Bot已停止长轮询监听");
        } catch (Exception e) {
            log.error("停止Bot长轮询失败: {}", e.getMessage(), e);
        } finally {
            workingTgBot = null;
            // 通知命令注册器 Bot 已停止
            merchantBotCommandRegister.setWorkingTgBot(null);
        }
    }

    /**
     * 启动 Bot
     * 1. 创建新的 TelegramBot 实例
     * 2. 删除 Webhook（使用长轮询模式）
     * 3. 设置消息更新监听器
     * 
     * @param config Bot 配置信息
     */
    private void startBot(MerchantBotsConfigEntity config) {
        try {
            // 创建 Bot 实例
            workingTgBot = new TelegramBot(config.getToken());

            // 删除 Webhook，使用长轮询模式
            workingTgBot.execute(new DeleteWebhook());

            // 设置更新监听器（this 实现了 UpdatesListener）
            workingTgBot.setUpdatesListener(this);
            
            // 通知命令注册器 Bot 已启动
            merchantBotCommandRegister.setWorkingTgBot(workingTgBot);

            log.info("Bot启动成功，userName: {}", config.getUserName());
        } catch (Exception e) {
            log.error("启动Bot失败，userName: {}, error: {}", config.getUserName(), e.getMessage(), e);
            workingTgBot = null;
            merchantBotCommandRegister.setWorkingTgBot(null);
        }
    }

}
