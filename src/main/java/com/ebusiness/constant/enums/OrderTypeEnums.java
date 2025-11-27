package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PAYOUT_ORDER_TYPE)
public enum OrderTypeEnums {

    @Schema(description = "1:UPI TO BANK_CARD")
    BANK(1),
    @Schema(description = "2:UPI TO UPI")
    UPI(2)    ;

    @EnumValue
    @ExcelEnumMessageCode
    private final int code;

    OrderTypeEnums(int code) {
        this.code = code;
    }
}



