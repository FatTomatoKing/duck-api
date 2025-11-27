package com.ebusiness.business.merchant.dto.rsp;

import com.ebusiness.constant.enums.ReceivePayoutTypeEnums;
import com.ebusiness.rouyi.excel.annotation.Excel;
import com.ebusiness.rouyi.excel.args.HandlerArgsBigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author suyh
 * @since 2025-11-20
 */
@Data
public class DataReceivePayoutQueryRspDto {
    // excel 字段位置排序
    protected static final int EXCEL_SORT_DATES = 100;
    protected static final int EXCEL_SORT_RECEIVE_PAYOUT_TYPE = 200;
    protected static final int EXCEL_SORT_MERCHANT_NAME = 300;
    protected static final int EXCEL_SORT_MERCHANT_ID = 400;
    protected static final int EXCEL_SORT_TOTAL_NUMBER = 500;
    protected static final int EXCEL_SORT_SUCCESS_NUMBER = 700;
    protected static final int EXCEL_SORT_SUCCESS_AMOUNT = 800;
    protected static final int EXCEL_SORT_SUCCESS_RATE = 900;
    protected static final int EXCEL_SORT_AVERAGE_TIME_SECONDS = 1000;

    @Schema(description = "【Date】")
    @Excel(sort = EXCEL_SORT_DATES, name = "Date")
    private Integer dates;

    @Schema(description = "【Type】", enumAsRef = true)
    @Excel(sort = EXCEL_SORT_RECEIVE_PAYOUT_TYPE, name = "Type")
    private ReceivePayoutTypeEnums receivePayoutType;

    @Schema(description = "【Merchant ID】实际是商户名称")
    @Excel(sort = EXCEL_SORT_MERCHANT_NAME, name = "Merchant ID")
    private String merchantName;

    @Schema(description = "【Merchant No】实际是商户ID")
    @Excel(sort = EXCEL_SORT_MERCHANT_ID, name = "Merchant No")
    private String merchantId;

    @Schema(description = "【Total Number of Orders】")
    @Excel(sort = EXCEL_SORT_TOTAL_NUMBER, name = "Total Number of Orders")
    private Integer totalNumber;

    /**
     * 代收：Status=2
     * 代付：Status=4
     */
    @Schema(description = "【Number of Successful Orders】")
    @Excel(sort = EXCEL_SORT_SUCCESS_NUMBER, name = "Number of Successful Orders")
    private Integer successNumber;

    /**
     * 代收：Status=2
     * 代付：Status=4
     */
    @Schema(description = "【Successful Amount】")
    @Excel(sort = EXCEL_SORT_SUCCESS_AMOUNT, name = "Successful Amount", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal successAmount;

    /**
     * 成功订单数量/订单数量
     */
    @Schema(description = "【Success Rate】")
    @Excel(sort = EXCEL_SORT_SUCCESS_RATE, name = "Success Rate", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_PERCENTAGE)
    private BigDecimal successRate;

    @Schema(description = "总时间，单位：秒。用于计算的")
    private Integer totalSeconds;

    @Schema(description = "【Average Order Processing Time (Seconds)】")
    @Excel(sort = EXCEL_SORT_AVERAGE_TIME_SECONDS, name = "Average Order Processing Time (Seconds)")
    private Integer averageSeconds;
}
