package com.ebusiness.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Bot 命令枚举
 * 统一管理所有支持的 Telegram Bot 命令
 * 
 * @author zard
 * @since 2025/11/26
 */
@Getter
@AllArgsConstructor
public enum MerchantBotCommandEnums {
    
    /** 显示聊天ID */
    SHOW_CHAT_ID("show_chat_id", "Show current chat_id"),
    
    /** 查询代收订单统计 */
    RECEIVE_ORDER_DATA("receive_order_data", "Query receive statistics."),
    
    /** 查询代付订单统计 */
    PAYOUT_ORDER_DATA("payout_order_data", "Query payout statistics."),
    
    /** 查询代付订单详情 */
    QUERY_PAYOUT_ORDER("query_payout_order", "Query payout orders. Supports input of Merchant Order Number/Platform Order Number/UTR");
    
    /** 命令名称 */
    private final String command;
    
    /** 命令描述 */
    private final String description;
    
    /**
     * 根据命令名称查找枚举
     * 
     * @param commandName 命令名称
     * @return 对应的枚举，未找到返回 null
     */
    public static MerchantBotCommandEnums fromCommand(String commandName) {
        if (commandName == null) {
            return null;
        }
        
        for (MerchantBotCommandEnums cmd : values()) {
            if (cmd.command.equals(commandName)) {
                return cmd;
            }
        }
        return null;
    }
    
    /**
     * 获取命令的完整格式（带斜杠）
     * 
     * @return 完整命令格式，如 "/show_chat_id"
     */
    public String getFullCommand() {
        return "/" + command;
    }
}

