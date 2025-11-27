package com.ebusiness.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zard
 * @since 2025/6/23
 */
@Data
public class SystemInfoVo {
    // 应用版本号
    @Schema(description = "应用版本")
    private String appVersion;
}
