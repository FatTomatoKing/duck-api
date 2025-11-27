package com.ebusiness.config.base.properties;

import com.ebusiness.config.base.properties.nested.CaptchaProperties;
import com.ebusiness.config.base.properties.nested.DictProperties;
import com.ebusiness.config.base.properties.nested.VersionProperties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;

/**
 * @author suyh
 * @since 2024-08-28
 */
@ConfigurationProperties(prefix = BaseProperties.PREFIX)
@Validated
@Data
public class BaseProperties {
    public static final String PREFIX = "community.base";

    /**
     * token 的有效时间
     */
    private Integer tokenSeconds = 30 * 60;

    @NestedConfigurationProperty
    @Valid
    private CaptchaProperties captcha = new CaptchaProperties();

    @NestedConfigurationProperty
    private VersionProperties system = new VersionProperties();

    @NestedConfigurationProperty
    private DictProperties dict = new DictProperties();
}
