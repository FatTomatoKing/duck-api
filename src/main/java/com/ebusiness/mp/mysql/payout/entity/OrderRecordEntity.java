package com.ebusiness.mp.mysql.payout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.constant.enums.ManualTypeEnums;
import com.ebusiness.constant.enums.OrderStatusEnums;
import com.ebusiness.constant.enums.OrderSubStatusEnums;
import com.ebusiness.constant.enums.OrderTypeEnums;
import com.ebusiness.mp.typehandler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 代付订单表
 * @Tabledescription order_record
 */
@Data
@TableName(value ="order_record", autoResultMap = true)
public class OrderRecordEntity implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "商户id【Merchant ID】")
    private String merchantId;

    @Schema(description = "订单号【Order Number】")
    private String orderNo;

    @Schema(description = "商户订单号【Merchant Order Number】")
    private String merchantOrderNo;

    @Schema(description = "订单金额【Order Amount】")
    private BigDecimal amount;

    @Schema(description = "代付upi【UPI】")
    private String upi;

    @Schema(description = "代付手机号【Payee Phone Number】")
    private String pnum;

    @Schema(description = "代理code【Agent Code】")
    private String code;

    @Schema(description = "订单类型[1-UPI转银行卡 | 2-UPI转UPI]【Withdrawal User Method】")
    private OrderTypeEnums orderType;

    @Schema(description = "调度得分")
    private BigDecimal score;

    @Schema(description = "收款人银行卡号【Withdrawal User Bank Card】")
    private String accountNo;

    @Schema(description = "收款人银行ifsc【IFSC】")
    private String ifsc;

    @Schema(description = "银行名称【Bank Name】")
    private String bankName;

    @Schema(description = "银行账户名【Account Holder Name】")
    private String accountHolderName;

    @Schema(description = "【Order Status】订单状态[0-下单失败｜1-已发起｜2-已调度｜3代付失败｜4-代付成功 | 5-调度超时 ｜7- 客户端上报未知｜ 8-风控 ｜ 9-限额 ｜ 10-UPI和客户端账号不匹配 | 11-多次调度失败]")
    private OrderStatusEnums status;

    @Schema(description = "日期")
    private Integer dates;

    @Schema(description = "创建时间【Create Time】")
    private Date created;

    @Schema(description = "更新时间【Updated Time】")
    private Date updated;

    @Schema(description = "调度时间【Scheduling Time】")
    private Date schedulingTime;

    @Schema(description = "客户端接单时间【Order Receiving Time】")
    private Date orderReceivingTime;

    @Schema(description = "订单完成时间【Finish Time】")
    private Date finishTime;

    @Schema(description = "upi结算前余额")
    private BigDecimal upiBudget;

    @Schema(description = "upi结算后余额")
    private BigDecimal upiSettle;

    @Schema(description = "商户扣除金额")
    private BigDecimal merchantAmount;

    @Schema(description = "商户余额")
    private BigDecimal merchantBalance;

    @Schema(description = "回调地址")
    private String callbackUrl;

    @Schema(description = "支付截图【Certificate Screenshot】")
    @TableField(value = "pay_screenshot", typeHandler = StringListTypeHandler.class)
    private List<String> payScreenshot;

    @Schema(description = "手续费")
    private BigDecimal fee;

    @Schema(description = "付款银行卡【Payer Bank Account】")
    private String payerBankAccount;

    @Schema(description = "支付平台【Platform】")
    private String platform;

    @Schema(description = "UTR")
    private String utr;

    @Schema(description = "收款人手机号")
    private String userPnum;

    @Schema(description = "人工标记[1-补单｜2-冲正]")
    @TableField("manual_label")
    private ManualTypeEnums manualType;

    @Schema(description = "用户邮箱")
    private String userEmail;

    @Schema(description = "用户ip")
    private String userIp;

    @Schema(description = "商户扩展字段 透传 json或字符串格式")
    private String ext;

    @Schema(description = "订单子状态[0-下单失败｜1-已发起｜2-已调度｜3-代付失败｜4-代付成功 | 5-调度超时 ｜7-客户端上报未知 ｜ 8-风控 ｜ 9-限额 ｜ 10-UPI和客户端账号不匹配]")
    private OrderSubStatusEnums subStatus;

    @Schema(description = "失败重试次数")
    private Integer failRetryCount;

    private String uid;
}