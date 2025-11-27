package com.ebusiness.constant.enums;

import lombok.Getter;

/**
 * @author zard
 * @since 2025/8/28
 */
@Getter
public enum AuditPlatformEnums {

    WEB_ADMIN("web_admin", "管理后台");

    private final String platform;
    private final String desc;

    AuditPlatformEnums(String platform, String desc) {
        this.platform = platform;
        this.desc = desc;
    }
}
