package com.ebusiness.business.merchant.dto.req;

import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.group.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.math.BigDecimal;

/**
 * 商户收益配置请求DTO
 * @author zard
 * @since 2025/11/21
 */
@Data
@Schema(description = "商户收益配置请求参数")
public class MerchantProfitConfigReqDto {

    @Schema(description = "主键ID")
    @Null(groups = ValidationGroups.Req.Create.class)
    @NotNull(groups = ValidationGroups.Req.Update.class)
    private Long id;

    @Schema(description = "商户ID")
    @NotBlank(groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    private String merchantId;

    @Schema(description = "代收收益比例")
    @NotNull(groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    private BigDecimal receiveProfitRatio;

    @Schema(description = "代付收益比例")
    @NotNull(groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    private BigDecimal payoutProfitRatio;

    @Schema(description = "开关[1-开启｜0-关闭]")
    @NotNull(groups = {ValidationGroups.Req.Create.class})
    private EnableStatusEnums enable;
}

