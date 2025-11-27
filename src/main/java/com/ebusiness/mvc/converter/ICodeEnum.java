package com.ebusiness.mvc.converter;

import com.fasterxml.jackson.annotation.JsonValue;
import org.springframework.lang.NonNull;

/**
 * @author suyh
 * @since 2025-08-31
 */
public interface ICodeEnum {
    String SUFFIX = "-enum";

    @JsonValue
    @NonNull
    String getCode();

}
