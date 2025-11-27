package com.ebusiness.mp.mysql.payout.entity;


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
 * 商户
 * @TableName merchant
 */
@TableName(value ="merchant")
@Data
public class MerchantEntity implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 商户id
     */
    private String merchantId;

    /**
     * 密钥
     */
    private String secretKey;

    /**
     * 商户余额
     */
    private BigDecimal balance;

    /**
     * 可不可用
     */
    @TableField("is_enabled")
    private EnableStatusEnums enable;

    /**
     * 备注
     */
    private String remark;

    /**
     * 白名单ip以逗号隔开
     */
    private String whitelistIp;

    /**
     * 创建时间
     */
    private Date created;

    /**
     * 更新时间
     */
    private Date updated;
}