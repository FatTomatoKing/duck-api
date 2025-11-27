package com.ebusiness.mp.mysql.payout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 
 * @TableName merchant_balance_change_log
 */
@TableName(value ="merchant_balance_change_log")
@Data
public class MerchantBalanceChangeLogEntity implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商户id
     */
    private String merchantId;

    /**
     * 变动前余额
     */
    private BigDecimal balanceBudget;

    /**
     * 变动后余额
     */
    private BigDecimal balanceSettle;

    /**
     * 变动金额
     */
    private BigDecimal amount;

    /**
     * 类型[1-扣款｜2-加款]
     */
    private Integer type;

    /**
     * 变动依据，【如下单单号，后台充值】
     */
    private String dependRemark;

    /**
     * 日期
     */
    private Integer dates;

    /**
     * 创建时间
     */
    private Date created;
}