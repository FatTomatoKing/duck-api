package com.ebusiness.business.merchant.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 商户类型配置查询请求DTO
 * @author zard
 * @since 2025/11/21
 */
@Data
@Schema(description = "商户类型配置查询参数")
public class MerchantTypeConfigQueryReqDto {

    @Schema(description = "商户id模糊搜索）")
    private String merchantIdLike;
}

