package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ManualTypeEnums {
    @Schema(description = "1-Order Supplement")
    ORDER_SUPPLEMENT(1, "Order Supplement"),

    @Schema(description = "2-Reversal")
    REVERSAL(2, "Reversal");

    @EnumValue
    private final int code;
    private final String description;
}