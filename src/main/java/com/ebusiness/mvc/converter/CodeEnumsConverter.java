package com.ebusiness.mvc.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.util.StringUtils;

/**
 * @author suyh
 * @since 2025-08-31
 */
@RequiredArgsConstructor
public class CodeEnumsConverter<E extends ICodeEnum> implements Converter<String, E> {
    private final Class<E> enumType;

    @Override
    public E convert(@NonNull String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }

        // 通过反射获取枚举所有常量
        E[] enumConstants = enumType.getEnumConstants();
        for (E enumConstant : enumConstants) {
            if (enumConstant.getCode().equals(code)) {
                return enumConstant;
            }
        }

        throw new IllegalArgumentException("Invalid " + enumType.getSimpleName() + " code: " + code);
    }
}
