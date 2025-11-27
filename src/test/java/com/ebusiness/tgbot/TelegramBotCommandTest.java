package com.ebusiness.tgbot;

import com.ebusiness.business.merchant.service.MerchantBotsConfigService;
import com.ebusiness.constant.enums.BotTypeEnums;
import com.ebusiness.constant.enums.MerchantBotCommandEnums;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotsConfigEntity;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandsScopeChat;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

/**
 * Test setting commands for unknown chat ID
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("zard")
public class TelegramBotCommandTest {

    @Autowired(required = false)
    private MerchantBotsConfigService merchantBotsConfigService;

    private static final Long TEST_CHAT_ID = -1002605046591L;

    @Test
    public void testSetCommandsForUnknownChatId() {
        // Get bot token
        MerchantBotsConfigEntity botConfig = merchantBotsConfigService.selectBotConfigByType(BotTypeEnums.MERCHANT);
        if (botConfig == null || botConfig.getToken() == null) {
            log.error("Bot not configured");
            return;
        }

        TelegramBot bot = new TelegramBot(botConfig.getToken());
        log.info("Testing chat ID: {}", TEST_CHAT_ID);

        try {
            // Build commands
            List<BotCommand> commands = new ArrayList<>();
            for (MerchantBotCommandEnums cmd : MerchantBotCommandEnums.values()) {
                commands.add(new BotCommand(cmd.getCommand(), cmd.getDescription()));
            }

            // Set commands
            SetMyCommands request = new SetMyCommands(commands.toArray(new BotCommand[0]))
                .scope(new BotCommandsScopeChat(TEST_CHAT_ID));
            
            BaseResponse response = bot.execute(request);

            if (response.isOk()) {
                log.info("✅ SUCCESS - Commands set for chatId: {}", TEST_CHAT_ID);
            } else {
                log.error("FAILED - chatId: {}, response: {}", TEST_CHAT_ID, response);
                // 如果没有与该机器人产生会话会报如下错误
                // FAILED - chatId: -1002605046591, response: BaseResponse{ok=false, error_code=400, description='Bad Request: chat not found', parameters=null}
            }
        } catch (Exception e) {
            log.error("❌ EXCEPTION - chatId: {}, error: {}", TEST_CHAT_ID, e.getMessage());
        }
    }
}

