package com.ebusiness.business.merchant.dto.rsp;

import com.ebusiness.business.common.dto.UuidRspDto;
import com.ebusiness.rouyi.excel.annotation.Excel;
import com.ebusiness.rouyi.excel.args.HandlerArgsBigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Merchant Income Detail Response DTO
 *
 * @author zard
 * @since 2025/11/20
 */
@Data
@Schema(description = "商户收益统计汇总响应实体")
public class MerchantRevenueStatisticRspDto implements UuidRspDto {

    protected static final int EXCEL_SORT_DATES = 100;
    protected static final int EXCEL_SORT_MERCHANT_NAME = 300;
    protected static final int EXCEL_SORT_MERCHANT_ID = 400;
    protected static final int EXCEL_SORT_MERCHANT_BALANCE = 500;
    protected static final int EXCEL_SORT_RECEIVE_SUCCESSFUL_AMOUNT = 600;
    protected static final int EXCEL_SORT_PAYOUT_SUCCESSFUL_AMOUNT = 700;
    protected static final int EXCEL_SORT_DIFFERENCE = 800;
    protected static final int EXCEL_SORT_PROFIT = 9000;

    @Schema(description = "日期")
    @Excel(sort = EXCEL_SORT_DATES, name = "Date")
    private Integer dates;

    @Schema(description = "【Merchant No】实际是商户ID")
    @Excel(sort = EXCEL_SORT_MERCHANT_ID, name = "Merchant No")
    private String merchantId;

    @Schema(description = "【Merchant ID】实际是商户名称")
    @Excel(sort = EXCEL_SORT_MERCHANT_NAME, name = "Merchant ID")
    private String merchantName;

    @Schema(description = "商户余额")
    @Excel(sort = EXCEL_SORT_MERCHANT_BALANCE, name = "Merchant Balance", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal merchantBalance;

    @Schema(description = "代收成功订单金额")
    @Excel(sort = EXCEL_SORT_RECEIVE_SUCCESSFUL_AMOUNT, name = "Receive Successful Amount", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal receiveSuccessfulAmount;

    @Schema(description = "代付成功订单金额")
    @Excel(sort = EXCEL_SORT_PAYOUT_SUCCESSFUL_AMOUNT, name = "Payout Successful Amount", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal payoutSuccessfulAmount;

    @Schema(description = "差额（代收-代付）")
    @Excel(sort = EXCEL_SORT_DIFFERENCE, name = "Difference", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal differenceAmount;

    @Schema(description = "利润")
    @Excel(sort = EXCEL_SORT_PROFIT, name = "Profit")
    private String profit;
}

