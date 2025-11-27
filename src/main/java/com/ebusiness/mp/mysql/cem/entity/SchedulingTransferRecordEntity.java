package com.ebusiness.mp.mysql.cem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.constant.enums.OrderAuditStatusEnums;
import com.ebusiness.constant.enums.OrderOriginEnums;
import com.ebusiness.constant.enums.PayTypePlusEnums;
import com.ebusiness.constant.enums.TransferStatusEnums;
import com.ebusiness.group.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author suyh
 * @since 2024-09-02
 */
@Data
@TableName(value = "scheduling_transfer_record", autoResultMap = true)
public class SchedulingTransferRecordEntity {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键id")
    @NotNull(groups = ValidationGroups.Req.Update.class)
    private Long id;

    @TableField("code")
    private String code;

    @TableField("pnum")
    private String pnum;

    /**
     * 支付类型【1:upi支付｜2:银行卡支付|3:UPI Bank Card】]
     */
    @TableField("pay_type")
    @Schema(description = "支付类型【Payment Method】")
    private PayTypePlusEnums payType;

    /**
     * @see com.ebusiness.constant.enums.PaymentModeEnums
     */
    @TableField(exist = false)
    @Schema(description = "【Payment Mode】")
    private Integer paymentMode;

    // v3.4.18.2 Payment Account字段改为Agent UPI（取自订单表upi）
    @TableField("upi")
    @Schema(description = "【Agent UPI】（取自upi）")
    private String upi;

    /**
     * 银行卡号
     */
    @TableField("card_no")
    @Schema(description = "银行卡号")
    private String cardNo;

    /**
     * 银行账号
     */
    @TableField("account")
    @Schema(description = "银行账号【实际是人名相当于账户名】")
    private String account;


    @TableField(exist = false)
    @Schema(description = "付款方upi【Payment UPI】")
    private String paymentUpi;

    @TableField("ifsc")
    private String ifsc;

    /**
     * 买家uid
     */
    @TableField("receiver_uid")
    @Schema(description = "买家uid")
    private String receiverUid;

    /**
     * 购买信息 [{"sku":"SKU123","quantity":10,"price":99.99},{"sku":"SKU456","quantity":5,"price":59.99}]
     */
    @TableField("order_info")
    @Schema(description = "购买信息 [{\"sku\":\"SKU123\",\"quantity\":10,\"price\":99.99},{\"sku\":\"SKU456\",\"quantity\":5,\"price\":59.99}]")
    private String orderInfo;

    /**
     * 物流信息 [{"carrier":"usps","trackingNumber":"123456"},{"carrier":"ups","trackingNumber":"789012"}]
     */
    @TableField("logistics_info")
    @Schema(description = "物流信息 [{\"carrier\":\"usps\",\"trackingNumber\":\"123456\"},{\"carrier\":\"ups\",\"trackingNumber\":\"789012\"}]")
    private String logisticsInfo;

    /**
     * 金额
     */
    @TableField("amount")
    @Schema(description = "金额")
    private BigDecimal amount;

    /**
     * 订单真实金额
     */
    @TableField("real_amount")
    @Schema(description = "订单真实金额")
    private BigDecimal realAmount;

    /**
     * cp订单号
     */
    @TableField("cp_order")
    @Schema(description = "cp订单号")
    private String cpOrder;

    /**
     * 我方生成订单号(= mchnt_order_no)
     */
    @TableField("svip_order_no")
    @Schema(description = "我方生成订单号(= mchnt_order_no)")
    private String svipOrderNo;

    /**
     * 我方生成订单号
     */
    @TableField("mchnt_order_no")
    @Schema(description = "我方生成订单号")
    private String mchntOrderNo;

    /**
     * vip的uid信息
     */
    @TableField("uid")
    @Schema(description = "vip的uid信息")
    private String uid;

    /**
     * 商户号
     */
    @TableField("pn")
    @Schema(description = "商户号")
    private String pn;

    @TableField("pkg")
    private String pkg;

    /**
     * 渠道号
     */
    @TableField("channel")
    @Schema(description = "渠道号")
    private String channel;

    /**
     * 状态（【1-等待中、2-成功（已付款已发货）、3-付款失败，4-已提交、 5-未发货， 6-代理商异常】）<br/>
     * 修改为： 1-调度中、2-成功（已付款已发货）、3-调度失败，4-已付款未发货, 5-审核中<br/>
     * 修改(20241029)：调度状态（1-调度中、2-成功（已付款已发货）、3-调度失败，4-已付款未发货, 5-审核中,6-黑名单uid订单,7-重复下单,订单失效）
     */
    @Schema(description = "状态")
    @TableField(exist = false)
    private TransferStatusEnums status;

    /**
     * 重写status的 get方法处理兜底值，如果数据库里边查询出来的数据有我方未定义的枚举，
     * 统一映射成兜底枚举 TransferStatusEnums.UNMATCHED_ENUM，
     * 示例：数据库 status = 100 => mybatis查询 statusField = 100 =>枚举映射（100未定义） status = TransferStatusEnums.UNMATCHED_ENUM
     * 其余情况均为正常映射
     *
     * @return 枚举状态值，未定义的状态码会返回 UNMATCHED_ENUM
     */
    public TransferStatusEnums getStatus() {
        status = null;

        if (statusField != null) {
            status = TransferStatusEnums.of(statusField);
        }

        return status;
    }

    /**
     * 设置状态枚举值
     * 注意：兜底枚举 UNMATCHED_ENUM 不会被持久化到数据库，会被设置为 null
     * 这样可以避免将兜底值写入数据库，保持数据库中的原始值不变
     *
     * @param status 要设置的状态枚举值
     * 注意：如果直接使用查询出来的 status 进行 updateById 操作，或手动赋值 status = TransferStatusEnums.UNMATCHED_ENUM
     * 当 status=TransferStatusEnums.UNMATCHED_ENUM 时，会因为 statusField 被设置为 null
     * 而导致 SQL 更新语句异常（SET 子句为空）
     */
    public void setStatus(TransferStatusEnums status) {
        this.status = status;
        this.statusField = (status != null && status != TransferStatusEnums.UNMATCHED_ENUM) ? status.getCode() : null;
    }

    @TableField(value = "status")
    private Integer statusField;

    /**
     * 权重分
     */
    @TableField("score")
    @Schema(description = "权重分")
    private Integer score;

    /**
     * 完成时间
     */
    @TableField("mtime")
    @Schema(description = "完成时间")
    private Date mtime;

    /**
     * 创建时间
     */
    @TableField("created")
    @Schema(description = "创建时间")
    private Date created;

    /**
     * 更新时间
     */
    @TableField("updated")
    @Schema(description = "更新时间")
    private Date updated;

    /**
     * 过期时间
     */
    @TableField("expire_time")
    @Schema(description = "过期时间")
    private Date expireTime;

    /**
     * 日期
     */
    @TableField("dates")
    @Schema(description = "日期")
    private Integer dates;

    /**
     * 赠品订单号
     */
    @TableField("transfer_order_no")
    @Schema(description = "赠品订单号")
    private String transferOrderNo;

    /**
     * UTR
     */
    @TableField("utr")
    private String utr;

    @TableField("order_audit_status")
    @Schema(description = "订单审计状态")
    private OrderAuditStatusEnums orderAuditStatus;

    @TableField("audit_user_id")
    @Schema(description = "订单审核用户主键ID")
    private Long auditUserId;

    /**
     * 3.4.3a: 修改成存放id 列表，如果历史存在昵称也直接追加即可。例如这样的11-23-34-45
     */
    @TableField("audit_user_nick")
    @Schema(description = "订单审核用户昵称")
    private String auditUserNick;

    @TableField("audit_remark")
    @Schema(description = "备注")
    private String auditRemark;

    @TableField("reason")
    @Schema(description = "派单失败原因：code 值为空时，认为派单失败。")
    private String reason;

    @TableField("scheduling_count")
    @Schema(description = "code当前额度单位时间调度的第几笔")
    private Integer schedulingCount;

    @TableField("origin")
    @Schema(description = "订单命中来源[1:短信,2:邮件,3:人工审核]")
    private OrderOriginEnums origin;

    @TableField("origin_id")
    @Schema(description = "命中来源表主键id")
    private Long originId;

    // v3.4.18.2 在Agent UPI列前面，加入Agent Account（取自订单表upi_card_no），Bank Code字段
    @TableField("upi_card_no")
    @Schema(description = "【Agent Account】 upi绑定银行卡号")
    private String upiCardNo;

    @TableField("ab_test_origin")
    @Schema(description = "1 - 30次上限 | 2 - 无30次上限 | 11 - 30次上限最近成功逻辑 | 12 - 30次上限测试逻辑 " +
            "21 - 无30次上限成功最近成功逻辑 | 22 - 无30次正常逻辑")
    private Integer abTestOrigin;

    @TableField("created_serial_no")
    @Schema(description = "下单订单序号")
    private Long createdSerialNo;

    @TableField("card_no_suffix")
    @Schema(description = "收款银行卡号后四位")
    private String cardNoSuffix;

    @TableField("success_serial_no")
    @Schema(description = "成功订单序号")
    private Long successSerialNo;

    @TableField("bank_code")
    @Schema(description = "银行编码")
    private String bankCode;

    @TableField("version")
    @Schema(description = "版本")
    private String version;
}
