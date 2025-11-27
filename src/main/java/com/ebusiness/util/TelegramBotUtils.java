package com.ebusiness.util;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.File;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.GetFile;
import com.pengrad.telegrambot.request.SendDocument;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.GetFileResponse;
import com.pengrad.telegrambot.response.SendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;

/**
 * @author zard
 * @since 2025/8/13
 */
@Slf4j
public class TelegramBotUtils {


    /**
     * 发送消息
     */
    public static void sendMessage(Long chatId, String text, TelegramBot currentBot) {
        try {
            SendMessage sendMessage = new SendMessage(chatId, text);
            sendMessage.parseMode(ParseMode.HTML);
            SendResponse sendResponse = currentBot.execute(sendMessage);
            if (sendResponse.isOk()) {
                log.info("send message success, chatId: {}, text: {}", chatId, text);
            } else {
                log.error("send message fail, chatId: {}, text: {}, errorCode: {}, description: {}",
                        chatId, text, sendResponse.errorCode(), sendResponse.description());
            }
        } catch (Exception e) {
            log.error("发送消息失败，chatId: {}, text: {}, error: {}", chatId, text, e.getMessage(), e);
        }
    }

    /**
     * 发送回复消息
     */
    public static void sendReplyMessage(Long chatId, String text, Integer replyToMessageId, TelegramBot currentBot) {
        try {
            SendMessage sendMessage = new SendMessage(chatId, text);
            sendMessage.parseMode(ParseMode.HTML);
            sendMessage.replyToMessageId(replyToMessageId);
            SendResponse sendResponse = currentBot.execute(sendMessage);
            if (sendResponse.isOk()) {
                log.info("send message success, chatId: {}, text: {}", chatId, text);
            } else {
                log.error("send message fail, chatId: {}, text: {}, errorCode: {}, description: {}",
                        chatId, text, sendResponse.errorCode(), sendResponse.description());
            }
        } catch (Exception e) {
            log.error("send message fail，chatId: {}, text: {}, error: {}", chatId, text, e.getMessage(), e);
        }
    }

    /**
     * 发送文档回复（使用File对象，带消息）
     *
     * @param chatId           聊天ID
     * @param file             文件对象
     * @param replyToMessageId 回复的消息ID
     * @param currentBot       机器人实例
     * @param caption          文档说明消息
     */
    public static void sendDocumentReply(Long chatId, Integer replyToMessageId, TelegramBot currentBot, java.io.File file, String caption) {
        try {
            if (!file.exists()) {
                log.error("File not found: {}", file.getAbsolutePath());
                return;
            }

            SendDocument sendDocument = new SendDocument(chatId, file);
            sendDocument.fileName(file.getName());
            sendDocument.replyToMessageId(replyToMessageId);

            // 添加消息说明
            if (caption != null && !caption.trim().isEmpty()) {
                sendDocument.caption(caption);
            }

            SendResponse sendResponse = currentBot.execute(sendDocument);
            if (sendResponse.isOk()) {
                log.info("send document success, chatId: {}, fileName: {}, caption: {}", chatId, file.getName(), caption);
            } else {
                log.error("send document fail, chatId: {}, fileName: {}, errorCode: {}, description: {}",
                        chatId, file.getName(), sendResponse.errorCode(), sendResponse.description());
            }
        } catch (Exception e) {
            log.error("send document fail, chatId: {}, fileName: {}, error: {}", chatId, file.getName(), e.getMessage(), e);
        }
    }


    public static String parseTgMessageFileUrl(@NonNull String fileId, @NonNull TelegramBot currentBot) {
        try {
            GetFile getFile = new GetFile(fileId);
            GetFileResponse fileResponse = currentBot.execute(getFile);
            if (fileResponse.isOk()) {
                File file = fileResponse.file();
                String token = currentBot.getToken();
                return "https://api.telegram.org/file/bot" + token + "/" + file.filePath();
            }
            log.error("GetFile failed, fileId: {}, errorCode: {}, description: {}",
                    fileId, fileResponse.errorCode(), fileResponse.description());
        } catch (Exception e) {
            log.error("parse file url failed, fileId: {}", fileId, e);
        }
        return null;
    }
}
