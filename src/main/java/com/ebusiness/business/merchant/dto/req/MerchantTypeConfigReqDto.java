package com.ebusiness.business.merchant.dto.req;

import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import com.ebusiness.group.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import javax.validation.constraints.Size;

/**
 * 商户类型配置请求DTO
 * @author zard
 * @since 2025/11/21
 */
@Data
@Schema(description = "商户类型配置请求参数")
public class MerchantTypeConfigReqDto {

    @Schema(description = "主键ID")
    @Null(groups = ValidationGroups.Req.Create.class)
    @NotNull(groups = ValidationGroups.Req.Update.class)
    private Long id;

    @Schema(description = "商户ID")
    @NotBlank(groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    private String merchantId;

    @Schema(description = "商户类型[ONLY_RECEIVE-仅代收｜ONLY_PAYOUT-仅代付｜BOTH-代收+代付]")
    @NotNull(groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    private MerchantTypeEnums merchantType;

    @Schema(description = "开关[1-开启｜0-关闭]")
    @NotNull(groups = {ValidationGroups.Req.Create.class})
    private EnableStatusEnums enable;

    @Schema(description = "描述")
    @Size(max = 512, groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    private String remark;
}

