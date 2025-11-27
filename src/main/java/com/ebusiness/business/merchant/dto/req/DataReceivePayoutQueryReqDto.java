package com.ebusiness.business.merchant.dto.req;

import com.ebusiness.constant.enums.ReceivePayoutTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author suyh
 * @since 2025-11-20
 */
@Data
public class DataReceivePayoutQueryReqDto {
    @Schema(description = "【Type】代收/代付", enumAsRef = true)
    @NotNull
    private ReceivePayoutTypeEnums receivePayoutType;

    @Schema(description = "【Merchant ID】实际是商户名称")
    private String merchantNameLike;

    @Schema(description = "【Merchant No】实际对应的是商户ID")
    private String merchantIdLike;
}
