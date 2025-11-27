package com.ebusiness.tgbot.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Telegram bot statistics DTO
 * 
 * @author zard
 * @since 2025/11/25
 */
@Data
public class TelegramBotStatisticsDto {
    // Today statistics
    private Integer todayTotalOrders = 0;
    private Integer todaySuccessOrders = 0;
    private BigDecimal todaySuccessRate = BigDecimal.ZERO;
    private BigDecimal todaySuccessAmount = BigDecimal.ZERO;
    // 代收才使用
    private Integer todayAvgCallback = 0;
    
    // Last 30 minutes statistics
    private Integer last30MinTotalOrders = 0;
    private Integer last30MinSuccessOrders = 0;
    private BigDecimal last30MinSuccessRate = BigDecimal.ZERO;
    private BigDecimal last30MinSuccessAmount = BigDecimal.ZERO;
    // 代收才使用
    private Integer last30MinAvgCallback = 0;
    
    // Last 1 hour statistics
    private Integer last1HourTotalOrders = 0;
    private Integer last1HourSuccessOrders = 0;
    private BigDecimal last1HourSuccessRate = BigDecimal.ZERO;
    private BigDecimal last1HourSuccessAmount = BigDecimal.ZERO;
    // 代收才使用
    private Integer last1HourAvgCallback = 0;
}

