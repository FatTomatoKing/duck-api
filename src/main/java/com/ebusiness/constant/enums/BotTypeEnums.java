package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * @author zard
 * @since 2025/7/18
 */
@Getter
public enum BotTypeEnums {
    @Schema(description = "1-MERCHANT")
    MERCHANT(1),

    ;

    @EnumValue
    private final int code;

    BotTypeEnums(int code) {
        this.code = code;
    }
}
