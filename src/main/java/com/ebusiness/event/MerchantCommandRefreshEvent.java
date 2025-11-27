package com.ebusiness.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 商户命令刷新事件
 * 当商户类型配置或白名单配置发生变化时触发
 * 用于通知系统重新注册该商户的 Telegram Bot 命令菜单
 * 
 * @author zard
 * @since 2025/11/26
 */
@Getter
public class MerchantCommandRefreshEvent extends ApplicationEvent {
    
    /** 商户ID */
    private final String merchantId;
    
    /** 聊天ID（可选，如果指定则只更新该聊天的命令） */
    private final Long chatId;
    
    /**
     * 构造方法 - 刷新指定商户的所有聊天命令
     * 
     * @param source 事件源
     * @param merchantId 商户ID
     */
    public MerchantCommandRefreshEvent(Object source, String merchantId) {
        super(source);
        this.merchantId = merchantId;
        this.chatId = null;
    }
    
    /**
     * 构造方法 - 刷新指定商户的指定聊天命令
     * 
     * @param source 事件源
     * @param merchantId 商户ID
     * @param chatId 聊天ID
     */
    public MerchantCommandRefreshEvent(Object source, String merchantId, Long chatId) {
        super(source);
        this.merchantId = merchantId;
        this.chatId = chatId;
    }
}

