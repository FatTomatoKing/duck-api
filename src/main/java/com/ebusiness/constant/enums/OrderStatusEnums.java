package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_ORDER_STATUS)
public enum OrderStatusEnums {

    @Schema(description = "0-下单失败")
    ORDER_FAILED(0),

    @Schema(description = "1-已发起")
    INITIATED(1),

    @Schema(description = "2-已调度")
    SCHEDULED(2),

    @Schema(description = "3-代付失败")
    PAYMENT_FAILED(3),

    @Schema(description = "4-代付成功")
    PAYMENT_SUCCESS(4),

    @Schema(description = "5-调度超时")
    SCHEDULING_TIMEOUT(5),

    @Schema(description = "7-客户端上报未知")
    CLIENT_REPORT_UNKNOWN(7),

    /**
     * v3.4.9
     * 注 7、8、9、10 在2025年06月13日需求有增加这几个枚举，之前并未给sql同步注释，
     * 此次给的sql显示缺少8、9、10状态的注释，目前存疑是不是客户忘记了同步sql
     */
    @Schema(description = "8-风控")
    RISK_CONTROL(8),

    @Schema(description = "9-限额")
    LIMIT(9),

    // suyh - 这个枚举名不能改，前端在使用通过字典
    @Schema(description = "10-UPI和客户端账号不匹配")
    UPI_AND_CLIENT_ACCOUNT_DO_NOT_MATCH(10),

    @Schema(description = "11-多次调度失败")
    MULTIPLE_SCHEDULING_FAILURES(11),

    // v3.5.3 新增状态
    @Schema(description = "12-银行处理中")
    BANK_PENDING(12),

    ;
    @EnumValue
    @ExcelEnumMessageCode
    private final int code;


}