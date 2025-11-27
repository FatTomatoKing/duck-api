package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * @author suyh
 * @since 2024-09-03
 */
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_ENABLE_STATUS)
public enum EnableStatusEnums {
    @Schema(description = "Enabled")
    ENABLE(1),
    @Schema(description = "Disabled")
    DISABLE(0),
    ;

    @EnumValue
    @ExcelEnumMessageCode
    private final int code;

    EnableStatusEnums(int code) {
        this.code = code;
    }
}
