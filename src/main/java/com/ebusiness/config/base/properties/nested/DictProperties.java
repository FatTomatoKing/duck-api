package com.ebusiness.config.base.properties.nested;

import lombok.Data;

/**
 * @author zard
 * @since 2025/8/13
 */
@Data
public class DictProperties {

    /**
     * 字典数据过期时间单位分钟
     */
    private int dictExpireMinutes = 5;
}
