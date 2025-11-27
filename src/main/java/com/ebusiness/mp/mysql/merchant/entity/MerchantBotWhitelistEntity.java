package com.ebusiness.mp.mysql.merchant.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.group.ValidationGroups;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

/**
 *商户机器人白名单表
 * TableName merchant_order_bot_whitelist
 */
@TableName(value ="merchant_bot_whitelist")
@Data
public class MerchantBotWhitelistEntity implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Null(groups = ValidationGroups.Req.Create.class)
    @NotNull(groups = ValidationGroups.Req.Update.class)
    private Long id;

    @Schema(description = "商户id")
    @NotBlank(groups = {ValidationGroups.Req.Create.class})
    @Size(max = 50)
    private String merchantId;

    @Schema(description = "聊天的唯一标识符")
    @NotBlank(groups = {ValidationGroups.Req.Create.class})
    @Size(max = 128)
    private String chatId;

    @Schema(description = "备注")
    @Size(max = 128)
    private String remark;

    @Schema(description = "是否开启")
    @TableField("is_enabled")
    @NotNull(groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    private EnableStatusEnums enable;

    @Schema(description = "创建时间")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date created;

    @Schema(description = "更新时间")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date updated;
}