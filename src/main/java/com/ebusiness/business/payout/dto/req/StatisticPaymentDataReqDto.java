package com.ebusiness.business.payout.dto.req;

import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticPaymentDataReqDto extends DatesRangeQueryReqDto {

    @Schema(description = "平台，如果传all 按照dates 维度进行统计，其他情况按照dates+platform 进行统计")
    private String platform;

    @Schema(description = "支付类型 支付类型 SVIP、awvun、Mobikwik")
    private String payoutType;

    @Schema(description = "订单金额下限")
    private BigDecimal merchantAmountLowerLimit;
    @Schema(description = "订单金额上限")
    private BigDecimal merchantAmountUpperLimit;

}
