package com.ebusiness.business.merchant.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 商户收益配置查询请求DTO
 * @author zard
 * @since 2025/11/21
 */
@Data
@Schema(description = "商户收益配置查询请求参数")
public class MerchantProfitConfigQueryReqDto {

    @Schema(description = "商户id like 查询)")
    private String merchantIdLike;

}

