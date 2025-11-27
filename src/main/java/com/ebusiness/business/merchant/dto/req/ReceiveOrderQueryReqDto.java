package com.ebusiness.business.merchant.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author suyh
 * @since 2025-11-20
 */
@Data
public class ReceiveOrderQueryReqDto {
    @Schema(description = "【Order No.】")
    private String cpOrder;
    @Schema(description = "【Order No.】")
    private String cpOrderLike;
    @Schema(description = "【Merchant Order No.】")
    private String mchntOrderNoLike;
    @Schema(description = "【Merchant No】下拉中取，精确")
    private String pn;
    // TODO: suyh - 待定
    @Schema(description = "【Push to Merchant】是否推送给商户", hidden = true)
    private Boolean pushed;
    @Schema(description = "【Buyer UID】")
    private String receiverUid;
    @Schema(description = "【Buyer UID】")
    private String receiverUidLike;
    @Schema(description = "【Order Amount】下拉固定金额")
    private BigDecimal orderAmount;
    @Schema(description = "【utr】")
    private String utr;
    @Schema(description = "【utr】")
    private String utrLike;
    @Schema(description = "【Agent UPI】")
    private String agentUpi;
    @Schema(description = "【Agent UPI】")
    private String agentUpiLike;
    @Schema(description = "【Dispatch Failure Reason】")
    private String reasonLike;
}
