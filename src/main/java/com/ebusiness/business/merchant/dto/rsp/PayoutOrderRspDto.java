package com.ebusiness.business.merchant.dto.rsp;

import com.ebusiness.constant.enums.OrderStatusEnums;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import com.ebusiness.rouyi.excel.annotation.Excel;
import com.ebusiness.rouyi.excel.args.HandlerArgsBigDecimal;
import com.ebusiness.util.DateUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author suyh
 * @since 2025-11-20
 */
@NoArgsConstructor
@Data
public class PayoutOrderRspDto {
    // excel 字段位置排序
    protected static final int EXCEL_SORT_DATES = 100;
    protected static final int EXCEL_SORT_CTIME = 200;
    protected static final int EXCEL_SORT_MTIME = 300;
    protected static final int EXCEL_SORT_CP_ORDER = 400;
    protected static final int EXCEL_SORT_MCHNT_ORDER_NO = 500;
    protected static final int EXCEL_SORT_MERCHANT_NAME = 600;
    protected static final int EXCEL_SORT_MERCHANT_NO = 700;
    protected static final int EXCEL_SORT_STATUS = 800;
    protected static final int EXCEL_SORT_PUSHED = 900;
    protected static final int EXCEL_SORT_USER_UID = 1000;
    protected static final int EXCEL_SORT_ORDER_AMOUNT = 1100;
    protected static final int EXCEL_SORT_UTR = 1200;
    protected static final int EXCEL_SORT_AGENT_UPI = 1300;
    protected static final int EXCEL_SORT_ORDER_PROCESSING_TIME_SECONDS = 1500;

    public PayoutOrderRspDto(OrderRecordEntity entity) {
        if (entity == null) {
            return;
        }

        this.dates = entity.getDates();
        this.created = entity.getCreated();
        this.finishTime = entity.getFinishTime();
        this.orderNo = entity.getOrderNo();
        this.merchantOrderNo = entity.getMerchantOrderNo();
        this.merchantId = entity.getMerchantId();
        this.status = entity.getStatus();
        if (entity.getStatus() != null) {
            switch (entity.getStatus()) {
                case ORDER_FAILED:
                case PAYMENT_FAILED:
                case PAYMENT_SUCCESS:
                    this.pushed = Boolean.TRUE;
                    break;
                default:
                    this.pushed = Boolean.FALSE;
                    break;
            }
        }
        this.uid = entity.getUid();
        this.amount = entity.getAmount();
        this.utr = entity.getUtr();
        this.agentUpi = entity.getUpi();

        // finish_time - created
        this.orderProcessingTimeSeconds = DateUtils.calculateProcessingTime(entity.getCreated(), entity.getFinishTime());
    }

    @Schema(description = "【Date】")
    @Excel(sort = EXCEL_SORT_DATES, name = "Date")
    private Integer dates;
    @Schema(description = "【Create Time】")
    @Excel(sort = EXCEL_SORT_CTIME, name = "Create Time")
    private Date created;
    @Schema(description = "【Completion Time】")
    @Excel(sort = EXCEL_SORT_MTIME, name = "Completion Time")
    private Date finishTime;
    @Schema(description = "【Order No】")
    @Excel(sort = EXCEL_SORT_CP_ORDER, name = "Order No")
    private String orderNo;
    @Schema(description = "【Merchant Order No】")
    @Excel(sort = EXCEL_SORT_MCHNT_ORDER_NO, name = "Merchant Order No")
    private String merchantOrderNo;
    @Schema(description = "【Merchant ID】实际是商户名称")
    @Excel(sort = EXCEL_SORT_MERCHANT_NAME, name = "Merchant ID")
    private String merchantName;
    @Schema(description = "【Merchant No】实际是商户ID")
    @Excel(sort = EXCEL_SORT_MERCHANT_NO, name = "Merchant No")
    private String merchantId;
    @Schema(description = "【Order Status】", enumAsRef = true)
    @Excel(sort = EXCEL_SORT_STATUS, name = "Order Status")
    private OrderStatusEnums status;
    // Pushed: order_record.status=(0,3,4)
    // Not Pushed，不等于（0,3,4）
    @Schema(description = "【Push to Merchant】")
    @Excel(sort = EXCEL_SORT_PUSHED, name = "Push to Merchant")
    private Boolean pushed;
    @Schema(description = "【User UID】")
    @Excel(sort = EXCEL_SORT_USER_UID, name = "User UID")
    private String uid;
    @Schema(description = "【Order Amount】")
    @Excel(sort = EXCEL_SORT_ORDER_AMOUNT, name = "Order Amount", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal amount;
    @Schema(description = "【UTR】")
    @Excel(sort = EXCEL_SORT_UTR, name = "UTR")
    private String utr;
    @Schema(description = "【Agent UPI】")
    @Excel(sort = EXCEL_SORT_AGENT_UPI, name = "Agent UPI")
    private String agentUpi;

    // finish_time - created
    @Schema(description = "【Order Processing Time(seconds)】")
    @Excel(sort = EXCEL_SORT_ORDER_PROCESSING_TIME_SECONDS, name = "Order Processing Time(seconds)")
    private Integer orderProcessingTimeSeconds;
}
