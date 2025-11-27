package com.ebusiness.mp.mysql.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.constant.enums.BotTypeEnums;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.TgTokenStatusEnums;
import com.ebusiness.group.ValidationGroups;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

/**
 * 机器人配置表
 * TableName merchant_bots_config
 */
@TableName(value = "merchant_bots_config")
@Data
public class MerchantBotsConfigEntity implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "机器人token")
    @NotBlank(groups = {ValidationGroups.Req.Create.class, ValidationGroups.Req.Update.class})
    @Size(max = 128)
    private String token;

    @Schema(description = "使用范围类型1-订单")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BotTypeEnums type;

    @Schema(description = "机器人用户名")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String userName;

    @Schema(description = "机器人昵称")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String nickName;

    @Schema(description = "Token状态[1-有效｜0-无效]")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private TgTokenStatusEnums tokenStatus;

    @Schema(description = "是否开启")
    @TableField("is_enabled")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private EnableStatusEnums enable;

    @Schema(description = "创建时间")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date created;

    @Schema(description = "更新时间")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date updated;
}