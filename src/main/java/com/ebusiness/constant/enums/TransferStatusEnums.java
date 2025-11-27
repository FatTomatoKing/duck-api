package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * @author suyh
 * @since 2024-09-03
 */
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_TRANSFER_STATUS)
public enum TransferStatusEnums {
    @Schema(description = "1-调度中")
    WAITING(1),
    @Schema(description = "2-成功（已付款已发货）")
    SUCCESS(2),
    @Schema(description = "3-调度失败")
    FAILED(3),
    @Schema(description = "4-已付款未发货")
    PAY_WAITING_DELIVER(4),
    @Schema(description = "5-审核中")
    AUDITING(5),
    @Schema(description = "6-黑名单uid订单")
    DENY_UID_ORDER(6),
    @Schema(description = "7-重复下单,订单失效")
    DUPLICATE_INVALID_ORDER(7),
    @Schema(description = "8-目前开发先占位,sql 还未同步, 前端目前先不要使用此字段后续还要修改")
    @JsonIgnore
    RESERVE_A_SEAT(8),
    @Schema(description = "-1-未匹配枚举，前端目前先不要使用此字段，此枚举是将所有我方未定义的枚举，但甲方数据库中存在的枚举值全部映射为-1，便于统计计数正确")
    @JsonIgnore
    UNMATCHED_ENUM(-1),

    ;

    @EnumValue
    @ExcelEnumMessageCode
    private final int code;

    TransferStatusEnums(int code) {
        this.code = code;
    }

    public static TransferStatusEnums of(int code) {
        for (TransferStatusEnums e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return UNMATCHED_ENUM;
    }
}
