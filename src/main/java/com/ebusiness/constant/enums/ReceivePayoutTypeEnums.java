package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.mvc.converter.ICodeEnum;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.lang.NonNull;

/**
 * @author suyh
 * @since 2025-11-21
 */
@AllArgsConstructor
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_RECEIVE_PAYOUT)
public enum ReceivePayoutTypeEnums implements ICodeEnum {
    RECEIVE(1),
    PAYOUT(2),
    ;

    @EnumValue
    @ExcelEnumMessageCode
    private final int codeInteger;

    @Override
    @NonNull
    public String getCode() {
        return codeInteger + SUFFIX;
    }
}
