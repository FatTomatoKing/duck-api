package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * @author suyh
 * @since 2024-10-17
 */
@Getter
public enum OrderOriginEnums {
    @Schema(description = "1-短信")
    SMS(1),
    @Schema(description = "2-邮件")
    EMAIL(2),
    @Schema(description = "3-人工审核")
    HUMAN(3),
    @Schema(description = "4-merchantQRCode")
    MERCHANT_QR_CODE(4),
    @Schema(description = "5-freecharge")
    FREECHARGE(5),
    ;

    @EnumValue
    private final int code;

    OrderOriginEnums(int code) {
        this.code = code;
    }
}
