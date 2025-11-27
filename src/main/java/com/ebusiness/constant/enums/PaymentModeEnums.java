package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.mvc.converter.ICodeEnum;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * @author suyh
 * @since 2024-09-04
 */
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_PAY_MODE)
public enum PaymentModeEnums implements ICodeEnum {
    @Schema(description = "1:常规")
    NORMAL(1),
    @Schema(description = "2:FreeCharge")
    FREE_CHARGE(2),
    @Schema(description = "3-Airtel")
    AIRTEL(3),
    @Schema(description = "-1-未匹配枚举，前端目前先不要使用此字段，此枚举是将所有我方未定义的枚举，但甲方数据库中存在的枚举值全部映射为-1，便于统计计数正确")
    @JsonIgnore
    UNMATCHED_ENUM(-1),

    ;

    @EnumValue
    private final Integer codeInteger;

    @JsonValue
    @ExcelEnumMessageCode
    private final String code;

    PaymentModeEnums(int code) {
        this.codeInteger = code;
        this.code = code + "";
    }

    public static PaymentModeEnums of(int code) {
        for (PaymentModeEnums e : values()) {
            if (e.codeInteger == code) {
                return e;
            }
        }
        return UNMATCHED_ENUM;
    }
}
