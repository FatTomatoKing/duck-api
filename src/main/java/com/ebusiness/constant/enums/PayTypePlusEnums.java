package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.mvc.converter.ICodeEnum;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author suyh
 * @since 2024-09-04
 */
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_PAY_TYPE_PLUS)
public enum PayTypePlusEnums implements ICodeEnum {
    @Schema(description = "1:UPI")
    UPI(1),
    @Schema(description = "2:银行卡支付")
    BANK(2),
    // scheduling_transfer_record加入新类型：pay_type=3
    // card_no为null，account字段为随机用户名，ifsc有值，upi_card_no有值。
    @Schema(description = "3-IFSC Bank Card")
    IFSC_BANK_CARD(3),

    ;

    @EnumValue
    private final Integer codeInteger;

    @JsonValue
    @ExcelEnumMessageCode
    private final String code;

    PayTypePlusEnums(int code) {
        this.codeInteger = code;
        this.code = code + "";
    }

    /**
     * 将 PaymentMethodDropdownEnums 映射到 PayTypePlusEnums
     * 映射关系：
     * PaymentMethodDropdownEnums.IFSC -> PayTypePlusEnums.IFSC_BANK_CARD and PayTypePlusEnums.BANK
     * PaymentMethodDropdownEnums.UPI -> PayTypePlusEnums.UPI
     *
     * @param paymentMethodDropdownEnums 支付方式下拉枚举
     * @return 对应的支付类型增强枚举，如果没有匹配的映射关系则返回null
     */
    public static List<PayTypePlusEnums> mapping(PaymentMethodDropdownEnums paymentMethodDropdownEnums) {
        if (paymentMethodDropdownEnums == null) {
            return null;
        }
        switch (paymentMethodDropdownEnums) {
            case IFSC: // IFSC 银行卡支付方式映射为 IFSC_BANK_CARD 支付类型
                return Arrays.asList(PayTypePlusEnums.IFSC_BANK_CARD, PayTypePlusEnums.BANK);
            case UPI: // UPI 支付方式映射为 UPI 支付类型
                return Collections.singletonList(PayTypePlusEnums.UPI);
            default:
                break;
        }
        // 未匹配到任何映射关系，返回null
        return null;
    }
}
