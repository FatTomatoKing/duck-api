package com.ebusiness.business.merchant.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author suyh
 * @since 2025-11-20
 */
@Data
public class PayoutOrderQueryReqDto {
    @Schema(description = "【Order No.】")
    private String orderNo;
    @Schema(description = "【Order No.】")
    private String orderNoLike;
    @Schema(description = "【Merchant Order No.】")
    private String merchantOrderNo;
    @Schema(description = "【Merchant Order No.】")
    private String merchantOrderNoLike;
    @Schema(description = "【Merchant No.】这里要的就是商户ID")
    private String merchantId;
    @Schema(description = "【Merchant No.】这里要的就是商户ID")
    private String merchantIdLike;
    // Pushed: order_record.status=(0,3,4)
    // Not Pushed，不等于（0,3,4）并且包含null 值的情况
    @Schema(description = "【Push to Merchant】是否推送给商户")
    private Boolean pushed;
    @Schema(description = "【User UID】")
    private String uid;
    @Schema(description = "【User UID】")
    private String uidLike;
    @Schema(description = "【Order Amount】区间下限")
    private BigDecimal amountLowerLimit;
    @Schema(description = "【Order Amount】区间上限")
    private BigDecimal amountUpperLimit;
    @Schema(description = "【utr】")
    private String utrLike;
    @Schema(description = "【UPI】")
    private String upi;
    @Schema(description = "【UPI】")
    private String upiLike;
}
