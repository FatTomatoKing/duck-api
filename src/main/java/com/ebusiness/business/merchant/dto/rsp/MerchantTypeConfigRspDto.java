package com.ebusiness.business.merchant.dto.rsp;

import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 商户类型配置响应DTO
 * @author zard
 * @since 2025/11/21
 */
@Data
@Schema(description = "商户类型配置响应参数")
public class MerchantTypeConfigRspDto {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商户ID")
    private String merchantId;

    @Schema(description = "商户名称")
    private String merchantName;

    @Schema(description = "商户类型[1-仅代收｜2-仅代付｜3-代收+代付]")
    private MerchantTypeEnums merchantType;

    @Schema(description = "开关[1-开启｜0-关闭]", enumAsRef = true)
    private EnableStatusEnums enable;

    @Schema(description = "描述")
    private String remark;

    @Schema(description = "创建时间")
    private Date created;

    @Schema(description = "更新时间")
    private Date updated;
}

