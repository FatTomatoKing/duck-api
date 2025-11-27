package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * @author suyh
 * @since 2024-09-06
 */
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_ORDER_AUDIT_STATUS)
public enum OrderAuditStatusEnums {
    @Schema(description = "0-正常")
    NORMAL(0),
    @Schema(description = "1-待审核")
    WAITING_PROCESS(1),
    @Schema(description = "2 存疑")
    DOUBT(2),
    @Schema(description = "3 审核通过")
    SUCCESS(3),
    @Schema(description = "4 拒绝")
    REJECTED(4),
    @Schema(description = "5-已存在异常转账记录")
    EXISTS_ABNORMAL_TRANSFER(5),
    ;

    @EnumValue
    @ExcelEnumMessageCode
    private final int code;

    OrderAuditStatusEnums(int code) {
        this.code = code;
    }
}
