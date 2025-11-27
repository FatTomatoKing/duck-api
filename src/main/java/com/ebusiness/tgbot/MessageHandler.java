package com.ebusiness.tgbot;

import com.ebusiness.business.merchant.service.MerchantBotsWhitelistService;
import com.ebusiness.business.merchant.service.TelegramBotStatisticsService;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantBotCommandEnums;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotWhitelistEntity;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.tgbot.dto.CommandDto;
import com.ebusiness.tgbot.dto.PayoutOrderDetailDto;
import com.ebusiness.tgbot.dto.TelegramBotStatisticsDto;
import com.ebusiness.tgbot.formatter.TelegramMessageFormatter;
import com.ebusiness.util.TelegramBotUtils;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;


/**
 * Telegram Bot 消息处理器
 * 负责处理所有来自 Telegram Bot 的消息和命令
 * 
 * 主要功能：
 * - 消息接收和验证
 * - 权限检查（白名单验证）
 * - 命令路由和分发
 * - 统计数据查询和格式化
 * - Bot 命令菜单管理
 * 
 * @author zard
 * @since 2025/11/25
 */
//@Component
@Slf4j
@RequiredArgsConstructor
public class MessageHandler {
    private final MerchantBotsWhitelistService merchantBotsWhitelistService;
    private final MerchantService merchantService;
    private final TelegramBotStatisticsService telegramBotStatisticsService;

    /**
     * 处理 Telegram Bot 收到的消息更新（入口方法）
     * 
     * 处理流程：
     * 1. 验证消息有效性（非空检查）
     * 2. 验证聊天权限（白名单检查）
     * 3. 验证是否为支持的命令
     * 4. 验证商户配置（启用状态检查）
     * 5. 分发命令到对应处理器
     * 
     * @param update Telegram 消息更新对象
     * @param telegramBot Telegram Bot 实例
     */
    public void processUpdateMessage(Update update, TelegramBot telegramBot) {
        // Step 1: 提取并验证消息
        Message message = update.message();
        if (message == null){
            log.warn("收到的更新中没有消息内容，忽略处理");
            return;
        }
        
        String text = message.text();
        if (!StringUtils.hasText(text)) {
            log.warn("消息文本为空，忽略处理");
            return;
        }

        String trimText = text.trim();
        Long chatId = message.chat().id();
        Integer messageId = message.messageId();
        
        log.info("收到消息 - chatId: {}, text: {}", chatId, trimText);
        
        // Step 2: 验证聊天权限（检查是否在白名单中）
        MerchantBotWhitelistEntity whitelistEntity = 
            merchantBotsWhitelistService.selectByChatId(String.valueOf(chatId));
        if (whitelistEntity == null){
            log.warn("聊天未授权（不在白名单中），chatId: {}", chatId);
            return;
        }

        // Step 3: 验证是否为支持的命令
        if (!isValidCommand(trimText)) {
            log.debug("非支持的命令或普通消息，忽略处理");
            return;
        }

        // Step 4: 验证商户配置是否启用
        String merchantId = whitelistEntity.getMerchantId();
        MerchantEntity merchantEntity = 
            merchantService.queryMerchantByMerchantId(merchantId, EnableStatusEnums.ENABLE);
        if (merchantEntity == null) {
            String enabledMerchantConfigErrMsg = String.format("The enabled merchant{%s} configuration does not exist", merchantId);
            TelegramBotUtils.sendReplyMessage(chatId, enabledMerchantConfigErrMsg, messageId, telegramBot);
            log.warn("商户配置不存在或未启用，merchantId: {}", merchantId);
            return;
        }
        
        // Step 6: 分发命令
        handleCommandMessage(trimText, chatId, messageId, telegramBot);
    }

    /**
     * 判断消息是否为支持的有效命令
     * 只有以下四个命令会返回 true：
     * - /show_chat_id
     * - /receive_order_data
     * - /payout_order_data
     * - /query_payout_order
     *
     * @param text 消息文本
     * @return true 如果是支持的命令
     */
    private boolean isValidCommand(String text) {
        if (!text.startsWith("/")) {
            return false;
        }
        
        // 检查是否以支持的命令开头（支持带参数的命令）
        for (MerchantBotCommandEnums cmd : MerchantBotCommandEnums.values()) {
            if (text.startsWith(cmd.getFullCommand())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 处理 Bot 命令分发
     * 解析命令文本，根据命令名称分发到对应的处理方法
     * 支持的命令：
     * - show_chat_id: 显示当前聊天ID
     * - receive_order_data: 查询代收订单统计
     * - payout_order_data: 查询代付订单统计
     * - query_payout_order: 查询代付订单详情
     * 
     * @param commandText 完整的命令文本（包含参数）
     * @param chatId 聊天ID
     * @param messageId 消息ID（用于回复）
     * @param telegramBot Telegram Bot 实例
     */
    private void handleCommandMessage(String commandText, Long chatId, Integer messageId, TelegramBot telegramBot) {
        CommandDto cmd = CommandDto.parse(commandText);
        if (cmd == null) {
            log.warn("命令格式无效: {}", commandText);
            return;
        }

        log.info("处理命令 - command: {}, argument: {}, chatId: {}", cmd.getCommand(), cmd.getArgument(), chatId);

        // 使用枚举匹配命令
        MerchantBotCommandEnums merchantBotCommandEnums = MerchantBotCommandEnums.fromCommand(cmd.getCommand());
        if (merchantBotCommandEnums == null) {
            log.warn("收到未知命令: {} from chat: {}", cmd.getCommand(), chatId);
            return;
        }

        // 根据枚举分发到对应处理方法
        switch (merchantBotCommandEnums) {
            case SHOW_CHAT_ID:
                handleShowChatId(chatId, messageId, telegramBot);
                break;

            case RECEIVE_ORDER_DATA:
                handleReceiveOrderData(chatId, messageId, telegramBot);
                break;

            case PAYOUT_ORDER_DATA:
                handlePayoutOrderData(chatId, messageId, telegramBot);
                break;

            case QUERY_PAYOUT_ORDER:
                handleQueryPayoutOrder(chatId, messageId, cmd, telegramBot);
                break;

            default:
                log.warn("命令枚举未处理: {} from chat: {}", merchantBotCommandEnums, chatId);
                break;
        }
    }

    /**
     * 处理 /show_chat_id 命令
     * 功能：显示当前聊天的 chat_id
     * 权限：任意用户都可以使用
     * 
     * @param chatId 聊天ID
     * @param messageId 消息ID（用于回复）
     * @param telegramBot Telegram Bot 实例
     */
    private void handleShowChatId(Long chatId, Integer messageId, TelegramBot telegramBot) {
        String showChatIdMsg = String.format("Current chat_id: <code>%d</code>", chatId);
        TelegramBotUtils.sendReplyMessage(chatId, showChatIdMsg, messageId, telegramBot);
        log.info("Sent chat_id to chat: {}", chatId);
    }

    /**
     * 处理 /receive_order_data 命令
     * 功能：查询并显示代收订单统计数据（今日/近30分钟/近1小时）
     * 权限：只有 Only Receive 和 Receive+Payout 类型的商户才能使用
     * 统计字段：总订单数、成功订单数、成功率、成功金额、平均回调时间
     * 
     * @param chatId 聊天ID
     * @param messageId 消息ID（用于回复）
     * @param telegramBot Telegram Bot 实例
     */
    private void handleReceiveOrderData(Long chatId, Integer messageId, TelegramBot telegramBot) {
        try {
            String merchantId = getMerchantIdByChatId(chatId);
            if (merchantId == null) {
                return;
            }

            TelegramBotStatisticsDto statistics = telegramBotStatisticsService.getReceiveStatistics(merchantId);
            String responseText = TelegramMessageFormatter.formatReceiveStatistics(statistics);
            TelegramBotUtils.sendReplyMessage(chatId, responseText, messageId, telegramBot);
            
            log.info("Sent receive order statistics to chat: {}, merchantId: {}", chatId, merchantId);

        } catch (Exception e) {
            log.error("Error handling receive_order_data command for chat: {}", chatId, e);
        }
    }

    /**
     * 处理 /payout_order_data 命令
     * 功能：查询并显示代付订单统计数据（今日/近30分钟/近1小时）
     * 权限：只有 Only Payout 和 Receive+Payout 类型的商户才能使用
     * 统计字段：总订单数、成功订单数、成功率、成功金额
     * 
     * @param chatId 聊天ID
     * @param messageId 消息ID（用于回复）
     * @param telegramBot Telegram Bot 实例
     */
    private void handlePayoutOrderData(Long chatId, Integer messageId, TelegramBot telegramBot) {
        try {
            String merchantId = getMerchantIdByChatId(chatId);
            if (merchantId == null) {
                return;
            }

            TelegramBotStatisticsDto statistics = telegramBotStatisticsService.getPayoutStatistics(merchantId);
            String responseText = TelegramMessageFormatter.formatPayoutStatistics(statistics);
            TelegramBotUtils.sendReplyMessage(chatId, responseText, messageId, telegramBot);
            
            log.info("Sent payout order statistics to chat: {}, merchantId: {}", chatId, merchantId);

        } catch (Exception e) {
            log.error("Error handling payout_order_data command for chat: {}", chatId, e);
        }
    }

    /**
     * 处理 /query_payout_order 命令
     * 功能：根据商户订单号/平台订单号/UTR 查询代付订单详情
     * 权限：只有 Only Payout 和 Receive+Payout 类型的商户才能使用
     * 如果未提供参数，则返回使用说明
     * 如果未找到订单，则提示未找到
     * 
     * @param chatId 聊天ID
     * @param messageId 消息ID（用于回复）
     * @param cmd 命令对象（包含命令和参数）
     * @param telegramBot Telegram Bot 实例
     */
    private void handleQueryPayoutOrder(Long chatId, Integer messageId, CommandDto cmd, TelegramBot telegramBot) {
        try {
            String merchantId = getMerchantIdByChatId(chatId);
            if (merchantId == null) {
                return;
            }

            if (!cmd.hasArgument()) {
                sendUsageInstructions(chatId, messageId, telegramBot);
                return;
            }

            List<PayoutOrderDetailDto> orderDetailList = telegramBotStatisticsService.queryPayoutOrder(merchantId, cmd.getArgument());

            if (CollectionUtils.isEmpty(orderDetailList)) {
                String notFoundMsg = String.format("The <b>%s</b> you entered did not find the order information.", TelegramMessageFormatter.escapeHtml(cmd.getArgument()));
                TelegramBotUtils.sendReplyMessage(chatId, notFoundMsg, messageId, telegramBot);
                return;
            }

            for (PayoutOrderDetailDto orderDetail : orderDetailList) {
                String responseText = TelegramMessageFormatter.formatPayoutOrderDetail(orderDetail);
                TelegramBotUtils.sendReplyMessage(chatId, responseText, messageId, telegramBot);
            }

            log.info("Sent payout order detail to chat: {}, query: {}", chatId, cmd.getArgument());

        } catch (Exception e) {
            log.error("Error handling query_payout_order command for chat: {}, argument: {}", chatId, cmd.getArgument(), e);
        }
    }

    /**
     * 发送 /query_payout_order 命令的使用说明
     * 当用户输入命令但未提供查询参数时调用
     * 说明内容包括电脑端和移动端的使用方式及示例
     * 
     * @param chatId 聊天ID
     * @param messageId 消息ID（用于回复）
     * @param telegramBot Telegram Bot 实例
     */
    private void sendUsageInstructions(Long chatId, Integer messageId, TelegramBot telegramBot) {
        String instructions =
                "<b>On a computer:</b> You can select the /query_payout_order command and press the Tab key.\n\n" +
                "<b>On a mobile device:</b> Long-press the /query_payout_order command, then enter Merchant Order Number / Platform Order Number / UTR.\n\n" +
                "<b>Example:</b>\n" +
                "<code>/query_payout_order 854487321384</code>";
        
        TelegramBotUtils.sendReplyMessage(chatId, instructions, messageId, telegramBot);
    }



    /**
     * 根据聊天ID获取商户ID
     * 从白名单表中查询 chatId 对应的商户信息
     * 如果聊天未授权（不在白名单中），返回 null
     * 
     * @param chatId 聊天ID
     * @return 商户ID，未找到返回 null
     */
    private String getMerchantIdByChatId(Long chatId) {
        MerchantBotWhitelistEntity whitelistEntity = merchantBotsWhitelistService.selectByChatId(String.valueOf(chatId));
        return whitelistEntity != null ? whitelistEntity.getMerchantId() : null;
    }

}
