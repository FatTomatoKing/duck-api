package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * @author zard
 * @since 2025/7/18
 */
public enum TgTokenStatusEnums {

    @Schema(description = "1-有效的")
    VALID(1),
    @Schema(description = "0-无效的")
    INVALID(0)
    ;

    // 后面字典交互统一使用code 与前端进行交互
    @EnumValue
    @JsonValue
    private final int code;

    TgTokenStatusEnums(int code) {
        this.code = code;
    }
}
