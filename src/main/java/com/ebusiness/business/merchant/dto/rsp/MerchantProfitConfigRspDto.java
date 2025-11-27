package com.ebusiness.business.merchant.dto.rsp;

import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商户收益配置响应DTO
 * @author zard
 * @since 2025/11/21
 */
@Data
@Schema(description = "商户收益配置响应参数")
public class MerchantProfitConfigRspDto {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商户ID")
    private String merchantId;

    @Schema(description = "商户名称")
    private String merchantName;

    @Schema(description = "商户类型 ONLY_RECEIVE|ONLY_PAYOUT|BOTH", enumAsRef = true)
    private MerchantTypeEnums merchantType;

    @Schema(description = "代收收益比例")
    private BigDecimal receiveProfitRatio;

    @Schema(description = "代付收益比例")
    private BigDecimal payoutProfitRatio;

    @Schema(description = "开关[1-开启｜0-关闭]", enumAsRef = true)
    private EnableStatusEnums enable;

    @Schema(description = "创建时间")
    private Date created;

    @Schema(description = "更新时间")
    private Date updated;
}

