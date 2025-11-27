package com.ebusiness.business.merchant.dto.rsp;

import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * @author zard
 * @since 2025/11/24
 */
@Data
public class MerchantBotWhitelistRspDto {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商户id")
    private String merchantId;

    @Schema(description = "商户名称")
    private String merchantName;

    @Schema(description = "商户类型[1-仅代收｜2-仅代付｜3-代收+代付]")
    private MerchantTypeEnums merchantType;

    @Schema(description = "聊天的唯一标识符")
    private String chatId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "开关[1-开启｜0-关闭]", enumAsRef = true)
    private EnableStatusEnums enable;

    @Schema(description = "创建时间")
    private Date created;

    @Schema(description = "更新时间")
    private Date updated;
}
