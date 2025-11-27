package com.ebusiness.business.merchant.dto.req;

import com.ebusiness.group.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * Merchant Income Statistic Request DTO
 *
 * @author zard
 * @since 2025/11/20
 */
@Data
@Schema(description = "商户收益汇总查询入参")
public class MerchantIncomeStatisticReqDto{

    @Schema(description = "商户ID")
    @Size(max = 255, groups = {ValidationGroups.Req.Query.class})
    private String merchantNameLike;
}

