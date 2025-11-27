package com.ebusiness.business.merchant.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zard
 * @since 2025/11/24
 */
@Data
public class MerchantBotWhitelistQueryReqDto {
    @Schema(description = "会话id模糊")
    private String chatIdLike;
    @Schema(description = "备注模糊")
    private String remarkLike;
    @Schema(description = "商户id 模糊查询")
    private String merchantIdLike;
}
