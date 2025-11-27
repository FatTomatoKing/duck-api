package com.ebusiness.mp.mysql.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.constant.enums.EnableStatusEnums;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商户收益配置实体
 * @author zard
 * @since 2025/11/21
 */
@Data
@TableName(value = "merchant_profit_config", autoResultMap = true)
public class MerchantProfitConfigEntity implements Serializable {


    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商户ID
     */
    @TableField("merchant_id")
    private String merchantId;

    /**
     * 代收收益比例
     */
    @TableField("receive_profit_ratio")
    private BigDecimal receiveProfitRatio;

    /**
     * 代付收益比例
     */
    @TableField("payout_profit_ratio")
    private BigDecimal payoutProfitRatio;

    /**
     * 开关状态[1-开启｜0-关闭]
     */
    @TableField("is_enabled")
    private EnableStatusEnums enable;

    /**
     * 创建时间
     */
    @TableField("created")
    private Date created;

    /**
     * 更新时间
     */
    @TableField("updated")
    private Date updated;
}

