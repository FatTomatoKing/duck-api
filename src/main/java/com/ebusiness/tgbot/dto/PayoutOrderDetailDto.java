package com.ebusiness.tgbot.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Payout order detail DTO for Telegram bot
 * 
 * @author zard
 * @since 2025/11/25
 */
@Data
public class PayoutOrderDetailDto {
    private String orderNo;              // Platform Order Number
    private String merchantOrderNo;      // Merchant Order Number
    private String created;              // Create Time
    private String finishTime;           // Finish Time
    private String merchantId;           // Merchant No
    private String status;               // Order Status
    private String uid;                  // User UID
    private BigDecimal amount;           // Order Amount
    private String utr;                  // UTR
    private String upi;                  // UPI
}

