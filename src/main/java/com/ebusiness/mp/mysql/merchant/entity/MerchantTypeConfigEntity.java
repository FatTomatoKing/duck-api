package com.ebusiness.mp.mysql.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 商户类型配置实体
 * @author zard
 * @since 2025/11/21
 */
@Data
@TableName(value = "merchant_type_config", autoResultMap = true)
public class MerchantTypeConfigEntity implements Serializable {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "商户ID")
    private String merchantId;


    @Schema(description = "商户类型 1|2|3", enumAsRef = true)
    @TableField("merchant_type")
    private MerchantTypeEnums merchantType;

    /**
     * 开关状态[1-开启｜0-关闭]
     */
    @TableField("is_enabled")
    private EnableStatusEnums enable;

    @Schema(description = "描述")
    private String remark;

    @Schema(description = "创建时间")
    private Date created;

    @Schema(description = "更新时间")
    private Date updated;
}
