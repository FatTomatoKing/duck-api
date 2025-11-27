package com.ebusiness.tgbot.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zard
 * @since 2025/11/26
 */
@Data
public class PayoutStatisticsDto {
    /**
     * 总数
     */
    private Integer totalNumber;
    /**
     * 成功订单数
     */
    private Integer successNumber;

    /**
     * 成功率
     */
    private BigDecimal successRate;

    /**
     * 成功金额
     */
    private BigDecimal successAmount;
}
