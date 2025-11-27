package com.ebusiness.tgbot;

import com.ebusiness.business.merchant.service.MerchantBotsWhitelistService;
import com.ebusiness.business.merchant.service.MerchantTypeConfigService;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantBotCommandEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import com.ebusiness.event.MerchantCommandRefreshEvent;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotWhitelistEntity;
import com.ebusiness.mp.mysql.merchant.entity.MerchantTypeConfigEntity;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandsScopeChat;
import com.pengrad.telegrambot.request.DeleteMyCommands;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 商户 Bot 命令注册器
 * 负责监听商户配置变更事件，自动刷新对应的 Telegram Bot 命令菜单
 * 
 * 功能：
 * - 监听商户类型配置变更事件
 * - 监听商户白名单配置变更事件
 * - 根据商户类型动态设置命令菜单
 * - 异步处理，不影响主业务流程
 * 
 * @author zard
 * @since 2025/11/26
 */
@Slf4j
//@Component
@RequiredArgsConstructor
public class MerchantBotCommandRegister {
    
    private final MerchantBotsWhitelistService merchantBotsWhitelistService;
    private final MerchantTypeConfigService merchantTypeConfigService;
    
    /** 当前运行的 Bot 实例（由 MerchantBotManager 设置） */
    private volatile TelegramBot workingTgBot;
    
    /**
     * 设置当前 Bot 实例
     * 由 MerchantBotManager 在 Bot 启动/停止时调用
     * 
     * @param bot Bot 实例，null 表示 Bot 已停止
     */
    public void setWorkingTgBot(TelegramBot bot) {
        this.workingTgBot = bot;
        log.info("更新 Bot 实例引用: {}", bot != null ? "Bot 已启动" : "Bot 已停止");
    }
    
    /**
     * 监听商户命令刷新事件
     * 确保即使命令注册失败也不影响主业务流程
     * 注：如果该群与tg没有交互过设置命令会失效
     * errorCode: 400, description: Bad Request: chat not found
     * @param event 商户命令刷新事件
     */
    @EventListener(MerchantCommandRefreshEvent.class)
    public void handleCommandRefreshEvent(MerchantCommandRefreshEvent event) {
        String merchantId = event.getMerchantId();
        Long specificChatId = event.getChatId();
        
        try {
            log.info("接收到商户命令刷新事件 - merchantId: {}, chatId: {}", merchantId, specificChatId);
            
            // 检查 Bot 是否运行
            TelegramBot bot = this.workingTgBot;
            if (bot == null) {
                log.warn("Bot 未运行，跳过命令刷新 - merchantId: {}", merchantId);
                return;
            }
            
            // 如果指定了 chatId，只刷新该聊天的命令
            if (specificChatId != null) {
                refreshCommandsForChat(bot, merchantId, specificChatId);
            } else {
                // 否则刷新该商户所有聊天的命令
                refreshCommandsForMerchant(bot, merchantId);
            }
            
        } catch (Exception e) {
            // 捕获所有异常，确保不影响主业务流程
            log.error("刷新商户命令失败，但不影响主流程 - merchantId: {}, chatId: {}", 
                merchantId, specificChatId, e);
        }
    }
    
    /**
     * 刷新指定商户所有聊天的命令
     * 
     * @param bot Telegram Bot 实例
     * @param merchantId 商户ID
     */
    private void refreshCommandsForMerchant(TelegramBot bot, String merchantId) {
        try {
            // 查询该商户的所有白名单聊天
            List<MerchantBotWhitelistEntity> whitelistEntities = 
                merchantBotsWhitelistService.selectListByMerchantId(merchantId);
            
            if (CollectionUtils.isEmpty(whitelistEntities)) {
                log.info("商户没有白名单聊天，无需刷新命令 - merchantId: {}", merchantId);
                return;
            }
            
            log.info("开始刷新商户所有聊天的命令 - merchantId: {}, 聊天数量: {}", 
                merchantId, whitelistEntities.size());
            
            // 遍历所有聊天，逐个刷新命令
            for (MerchantBotWhitelistEntity entity : whitelistEntities) {
                try {
                    Long chatId = Long.parseLong(entity.getChatId());
                    refreshCommandsForChat(bot, merchantId, chatId);
                } catch (Exception e) {
                    log.error("刷新单个聊天命令失败 - merchantId: {}, chatId: {}", 
                        merchantId, entity.getChatId(), e);
                    // 继续处理下一个聊天
                }
            }
            
        } catch (Exception e) {
            log.error("刷新商户所有聊天命令失败 - merchantId: {}", merchantId, e);
        }
    }
    
    /**
     * 刷新指定聊天的命令
     * 
     * @param bot Telegram Bot 实例
     * @param merchantId 商户ID
     * @param chatId 聊天ID
     */
    private void refreshCommandsForChat(TelegramBot bot, String merchantId, Long chatId) {
        try {
            log.debug("刷新聊天命令 - merchantId: {}, chatId: {}", merchantId, chatId);
            
            // 1. 清除旧命令
            clearCommands(bot, chatId);
            
            // 2. 设置新命令
            setCommands(bot, merchantId, chatId);
            
            log.info("聊天命令刷新成功 - merchantId: {}, chatId: {}", merchantId, chatId);
            
        } catch (Exception e) {
            log.error("刷新聊天命令失败 - merchantId: {}, chatId: {}", merchantId, chatId, e);
        }
    }
    
    /**
     * 清除聊天的旧命令
     * 
     * @param bot Telegram Bot 实例
     * @param chatId 聊天ID
     */
    private void clearCommands(TelegramBot bot, Long chatId) {
        try {
            DeleteMyCommands deleteCommands = new DeleteMyCommands()
                .scope(new BotCommandsScopeChat(chatId));
            BaseResponse baseResponse = bot.execute(deleteCommands);
            if (baseResponse.isOk()){
                log.info("清除聊天旧命令成功 - chatId: {}", chatId);
            } else {
                log.error("清除聊天旧命令失败 - chatId: {}, baseResponse: {}", chatId, baseResponse);
            }
        } catch (Exception e) {
            log.warn("清除聊天旧命令失败（可能不存在旧命令）- chatId: {}", chatId);
        }
    }
    
    /**
     * 设置聊天的新命令
     * 根据商户类型动态设置命令列表
     * 
     * @param bot Telegram Bot 实例
     * @param merchantId 商户ID
     * @param chatId 聊天ID
     */
    private void setCommands(TelegramBot bot, String merchantId, Long chatId) {
        // 构建命令列表
        List<BotCommand> commands = buildCommandList(merchantId);
        
        if (commands.isEmpty()) {
            log.warn("没有可用命令 - merchantId: {}, chatId: {}", merchantId, chatId);
            return;
        }
        
        // 设置命令到 Telegram
        try {
            BotCommandsScopeChat scope = new BotCommandsScopeChat(chatId);
            SetMyCommands setMyCommands = new SetMyCommands(
                commands.toArray(new BotCommand[0])
            );
            setMyCommands.scope(scope);
            
            BaseResponse response = bot.execute(setMyCommands);
            
            if (response.isOk()) {
                log.info("设置聊天命令成功 - merchantId: {}, chatId: {}, 命令数量: {}", 
                    merchantId, chatId, commands.size());
            } else {
                log.error("设置聊天命令失败 - merchantId: {}, chatId: {}, response: {}",
                    merchantId, chatId, response);
            }
        } catch (Exception e) {
            log.error("设置聊天命令异常 - merchantId: {}, chatId: {}", merchantId, chatId, e);
        }
    }
    
    /**
     * 根据商户类型构建命令列表
     * 
     * @param merchantId 商户ID
     * @return 命令列表
     */
    private List<BotCommand> buildCommandList(String merchantId) {
        List<BotCommand> commands = new ArrayList<>();
        
        // 所有用户都可以使用的命令
        commands.add(createBotCommand(MerchantBotCommandEnums.SHOW_CHAT_ID));
        
        // 查询商户类型配置
        MerchantTypeConfigEntity typeConfig = merchantTypeConfigService.selectEntityByMerchantId(
            merchantId, EnableStatusEnums.ENABLE, MerchantTypeConfigEntity::getMerchantType
        );
        
        if (typeConfig == null) {
            log.warn("商户类型配置不存在或未启用 - merchantId: {}", merchantId);
            return commands;
        }
        
        MerchantTypeEnums merchantType = typeConfig.getMerchantType();
        
        // 根据商户类型添加对应命令
        switch (merchantType) {
            case ONLY_RECEIVE:
                // 仅代收：添加代收命令
                commands.add(createBotCommand(MerchantBotCommandEnums.RECEIVE_ORDER_DATA));
                break;
                
            case ONLY_PAYOUT:
                // 仅代付：添加代付相关命令
                commands.add(createBotCommand(MerchantBotCommandEnums.PAYOUT_ORDER_DATA));
                commands.add(createBotCommand(MerchantBotCommandEnums.QUERY_PAYOUT_ORDER));
                break;
                
            case RECEIVE_AND_PAYOUT:
                // 代收+代付：添加所有命令
                commands.add(createBotCommand(MerchantBotCommandEnums.RECEIVE_ORDER_DATA));
                commands.add(createBotCommand(MerchantBotCommandEnums.PAYOUT_ORDER_DATA));
                commands.add(createBotCommand(MerchantBotCommandEnums.QUERY_PAYOUT_ORDER));
                break;
                
            default:
                log.warn("未知的商户类型 - merchantId: {}, merchantType: {}", merchantId, merchantType);
                break;
        }
        
        return commands;
    }
    
    /**
     * 创建 Bot 命令对象
     * 
     * @param commandEnum 命令枚举
     * @return Bot 命令对象
     */
    private BotCommand createBotCommand(MerchantBotCommandEnums commandEnum) {
        return new BotCommand(commandEnum.getCommand(), commandEnum.getDescription());
    }
}
