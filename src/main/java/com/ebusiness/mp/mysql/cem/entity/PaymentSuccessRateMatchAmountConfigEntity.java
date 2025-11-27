package com.ebusiness.mp.mysql.cem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author suyh
 * @since 2025-05-30
 */
@Data
@TableName(value = "payment_success_rate_match_amount_config", autoResultMap = true)
public class PaymentSuccessRateMatchAmountConfigEntity {
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "匹配金额值")
    private BigDecimal matchAmount;

    @TableField("is_enabled")
    private EnableStatusEnums enable;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date created;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date updated;
}
