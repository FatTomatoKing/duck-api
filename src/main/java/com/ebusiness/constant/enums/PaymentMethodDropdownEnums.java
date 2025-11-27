package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.mvc.converter.ICodeEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * @author zard
 * @since 2025/9/12
 * @description 支付方式下拉选择枚举
 * 用于前端下拉列表显示，仅包含可选择的支付方式选项
 * 与 {@link PaymentMethodEnums｝ 的区别：不包含 BOTH(3) 选项，避免用户在下拉中选择 BOTH(3)
 * v3.4.18.2
 */
@Getter
@SuppressWarnings("unused")
public enum PaymentMethodDropdownEnums implements ICodeEnum {

    IFSC(1, "IFSC Bank Card"),
    UPI(2, "UPI"),
    ;

    @EnumValue
    private final Integer codeInteger;

    // 主要方便前端处理枚举，前端使用整数处理枚举会有一些麻烦。
    @JsonValue
    private final String code;

    private final String label;

    PaymentMethodDropdownEnums(Integer codeInteger, String label) {
        this.codeInteger = codeInteger;
        this.code = codeInteger + "";
        this.label = label;
    }
}
