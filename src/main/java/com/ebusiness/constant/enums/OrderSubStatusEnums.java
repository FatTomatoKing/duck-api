package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum OrderSubStatusEnums {
    @Schema(description = "0-下单失败")
    ORDER_FAILED(0, "下单失败"),

    @Schema(description = "1-已发起")
    ORDER_INITIATED(1, "已发起"),

    @Schema(description = "2-已调度")
    ORDER_DISPATCHED(2, "已调度"),

    @Schema(description = "3-代付失败")
    PAYMENT_FAILED(3, "代付失败"),

    @Schema(description = "4-代付成功")
    PAYMENT_SUCCESS(4, "代付成功"),

    @Schema(description = "5-调度超时")
    DISPATCH_TIMEOUT(5, "调度超时"),

    @Schema(description = "7-客户端上报未知")
    CLIENT_REPORT_UNKNOWN(7, "客户端上报未知"),

    @Schema(description = "8-风控")
    RISK_CONTROL(8, "风控"),

    @Schema(description = "9-限额")
    LIMIT_EXCEEDED(9, "限额"),

    @Schema(description = "10-upi和客户端账号不匹配")
    ACCOUNT_MISMATCH(10, "upi和客户端账号不匹配");

    @EnumValue
    private final int code;
    private final String description;
}
