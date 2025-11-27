package com.ebusiness.business.merchant.dto.rsp;

import com.ebusiness.constant.enums.TransferStatusEnums;
import com.ebusiness.mp.mysql.cem.entity.SchedulingTransferRecordEntity;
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
public class ReceiveOrderRspDto {
    // excel 字段位置排序
    protected static final int EXCEL_SORT_DATES = 100;
    protected static final int EXCEL_SORT_CTIME = 200;
    protected static final int EXCEL_SORT_MTIME = 300;
    protected static final int EXCEL_SORT_CP_ORDER = 400;
    protected static final int EXCEL_SORT_MCHNT_ORDER_NO = 500;
    protected static final int EXCEL_SORT_MERCHANT_ID = 600;
    protected static final int EXCEL_SORT_MERCHANT_NO = 700;
    protected static final int EXCEL_SORT_STATUS = 800;
    protected static final int EXCEL_SORT_PUSHED = 900;
    protected static final int EXCEL_SORT_BUYER_UID = 1000;
    protected static final int EXCEL_SORT_ORDER_AMOUNT = 1100;
    protected static final int EXCEL_SORT_UTR = 1200;
    protected static final int EXCEL_SORT_AGENT_UPI = 1300;
    protected static final int EXCEL_SORT_REASON = 1400;
    protected static final int EXCEL_SORT_ORDER_PROCESSING_TIME_SECONDS = 1500;

    public ReceiveOrderRspDto(SchedulingTransferRecordEntity entity) {
        if (entity == null) {
            return;
        }

        this.dates = entity.getDates();
        this.created = entity.getCreated();
        this.mtime = entity.getMtime();
        this.cpOrder = entity.getCpOrder();
        this.mchntOrderNo = entity.getMchntOrderNo();
        // this.merchantId = entity.getMerchantId(); // TODO: suyh - 待定
        // this.merchantNo = entity.getMerchantNo(); // TODO: suyh - 待定
        this.status = entity.getStatus();
        // this.pushed = entity.getPushed(); // TODO: suyh - 待定
        this.receiverUid = entity.getReceiverUid();
        this.amount = entity.getAmount();
        this.utr = entity.getUtr();
        this.agentUpi = entity.getUpi();
        this.reason = entity.getReason();

        // mtime - created
        this.orderProcessingTimeSeconds = DateUtils.calculateProcessingTime(entity.getCreated(), entity.getMtime());
    }

    @Schema(description = "【Date】")
    @Excel(sort = EXCEL_SORT_DATES, name = "Date")
    private Integer dates;
    @Schema(description = "【Create Time】")
    @Excel(sort = EXCEL_SORT_CTIME, name = "Create Time")
    private Date created;
    @Schema(description = "【Completion Time】")
    @Excel(sort = EXCEL_SORT_MTIME, name = "Completion Time")
    private Date mtime;
    @Schema(description = "【Order No】")
    @Excel(sort = EXCEL_SORT_CP_ORDER, name = "Order No")
    private String cpOrder;
    @Schema(description = "【Merchant Order No】")
    @Excel(sort = EXCEL_SORT_MCHNT_ORDER_NO, name = "Merchant Order No")
    private String mchntOrderNo;
    @Schema(description = "【Merchant ID】")
    @Excel(sort = EXCEL_SORT_MERCHANT_ID, name = "Merchant ID")
    private String merchantId;
    @Schema(description = "【Merchant No】")
    @Excel(sort = EXCEL_SORT_MERCHANT_NO, name = "Merchant No")
    private String merchantNo;
    @Schema(description = "【Order Status】", enumAsRef = true)
    @Excel(sort = EXCEL_SORT_STATUS, name = "Order Status")
    private TransferStatusEnums status;
    // TODO: suyh - 待定
    @Schema(description = "【Push to Merchant】", hidden = true)
    @Excel(sort = EXCEL_SORT_PUSHED, name = "Push to Merchant")
    private Boolean pushed;
    @Schema(description = "【Buyer UID】")
    @Excel(sort = EXCEL_SORT_BUYER_UID, name = "Buyer UID")
    private String receiverUid;
    @Schema(description = "【Order Amount】")
    @Excel(sort = EXCEL_SORT_ORDER_AMOUNT, name = "Order Amount", argsJson = HandlerArgsBigDecimal.JSON_DECIMAL_FORMAT_FIXED_TWO)
    private BigDecimal amount;
    @Schema(description = "【UTR】")
    @Excel(sort = EXCEL_SORT_UTR, name = "UTR")
    private String utr;
    @Schema(description = "【Agent UPI】")
    @Excel(sort = EXCEL_SORT_AGENT_UPI, name = "Agent UPI")
    private String agentUpi;
    @Schema(description = "【Dispatch Failure Reason】")
    @Excel(sort = EXCEL_SORT_REASON, name = "Dispatch Failure Reason")
    private String reason;

    // mtime - created
    @Schema(description = "【Order Processing Time(seconds)】")
    @Excel(sort = EXCEL_SORT_ORDER_PROCESSING_TIME_SECONDS, name = "Order Processing Time(seconds)")
    private Integer orderProcessingTimeSeconds;
}
