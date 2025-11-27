package com.ebusiness.business.payout.dto.rsp;

import com.ebusiness.business.common.dto.UuidRspDto;
import com.ebusiness.rouyi.excel.annotation.Excel;
import com.ebusiness.rouyi.excel.args.HandlerArgsBigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticPaymentDataRspDto implements UuidRspDto {
    public static final String MESSAGE_PREFIX = "excel.title.StatisticPaymentDataRspDto";

    // excel 字段位置排序
    protected static final int EXCEL_SORT_DATES = 100;
    protected static final int EXCEL_SORT_PAYOUT_TYPE = 150;
    protected static final int EXCEL_SORT_PLATFORM = 200;
    protected static final int EXCEL_SORT_ORDER_AMOUNT = 300;
    protected static final int EXCEL_SORT_MERCHANT_AMOUNT = 400;
    protected static final int EXCEL_SORT_FEE = 500;
    protected static final int EXCEL_SORT_PENDING_SCHEDULING_COUNT = 600;
    protected static final int EXCEL_SORT_PROCESSING_COUNT = 700;

    protected static final int EXCEL_SORT_TOTAL_ORDER_COUNT = 800;
    protected static final int EXCEL_SORT_UNKNOWN_ERROR_COUNT = 900;
    protected static final int EXCEL_SORT_FAIL_COUNT = 1000;
    protected static final int EXCEL_SORT_MULTIPLE_SCHEDULING_FAIL_COUNT = 1050;


    protected static final int EXCEL_SORT_SUCCESS_ORDER_COUNT = 1100;
    protected static final int EXCEL_SORT_SUCCESS_RATE = 1200;
    protected static final int EXCEL_SORT_PAYMENT_TIME_SECOND = 1300;

    @Schema(description = "日期")
    @Excel(sort = EXCEL_SORT_DATES, name = "dates", nameCode = MESSAGE_PREFIX + ".dates")
    private Integer dates;

    @Schema(description = "支付类型 SVIP、awvun、Mobikwik")
    @Excel(sort = EXCEL_SORT_PAYOUT_TYPE, name = "Payout Type", nameCode = MESSAGE_PREFIX + ".payoutType")
    private String payoutType;

    @Schema(description = "平台")
    @Excel(sort = EXCEL_SORT_PLATFORM, name = "platform", nameCode = MESSAGE_PREFIX + ".platform")
    private String platform;

    @Schema(description = "订单金额")
    @Excel(sort = EXCEL_SORT_ORDER_AMOUNT, name = "orderAmount", nameCode = MESSAGE_PREFIX + ".orderAmount", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal orderAmount;

    @Schema(description = "代付金额")
    @Excel(sort = EXCEL_SORT_MERCHANT_AMOUNT, name = "merchantAmount", nameCode = MESSAGE_PREFIX + ".merchantAmount", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal merchantAmount;

    @Schema(description = "手续费")
    @Excel(sort = EXCEL_SORT_FEE, name = "fee", nameCode = MESSAGE_PREFIX + ".fee", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal fee;

    @Schema(description = "待调度订单总数")
    @Excel(sort = EXCEL_SORT_PENDING_SCHEDULING_COUNT, name = "pendingSchedulingCount", nameCode = MESSAGE_PREFIX + ".pendingSchedulingCount")
    private Integer pendingSchedulingCount;

    @Schema(description = "处理中订单总数")
    @Excel(sort = EXCEL_SORT_PROCESSING_COUNT, name = "processingCount", nameCode = MESSAGE_PREFIX + ".processingCount")
    private Integer processingCount;

    @Schema(description = "订单总数")
    @Excel(sort = EXCEL_SORT_TOTAL_ORDER_COUNT, name = "totalOrderCount", nameCode = MESSAGE_PREFIX + ".totalOrderCount")
    private Integer totalOrderCount;

    @Schema(description = "未知错误订单总数 Status=7客户端未上报")
    @Excel(sort = EXCEL_SORT_UNKNOWN_ERROR_COUNT, name = "unknownErrorCount", nameCode = MESSAGE_PREFIX + ".unknownErrorCount")
    private Integer unknownErrorCount;

    @Schema(description = "失败订单总数 status=3 代付失败")
    @Excel(sort = EXCEL_SORT_FAIL_COUNT, name = "failCount", nameCode = MESSAGE_PREFIX + ".failCount")
    private Integer failCount;


    @Schema(description = "多次调度失败订单总数 status=11 ")
    @Excel(sort = EXCEL_SORT_FAIL_COUNT, name = "multipleSchedulingFailCount", nameCode = MESSAGE_PREFIX + ".multipleSchedulingFailCount")
    private Integer multipleSchedulingFailCount;


    @Schema(description = "成功订单数")
    @Excel(sort = EXCEL_SORT_SUCCESS_ORDER_COUNT, name = "successOrderCount", nameCode = MESSAGE_PREFIX + ".successOrderCount")
    private Integer successOrderCount;

    @Schema(description = "成功率")
    @Excel(sort = EXCEL_SORT_SUCCESS_RATE, name = "successRate", nameCode = MESSAGE_PREFIX + ".successRate", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_PERCENTAGE)
    private BigDecimal successRate;

    @Schema(description = "付款时间")
    @Excel(sort = EXCEL_SORT_PAYMENT_TIME_SECOND, name = "paymentTimeSecond", nameCode = MESSAGE_PREFIX + ".paymentTimeSecond")
    private Long paymentTimeSecond;

}
