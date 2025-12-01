package com.ebusiness.config.debezium.properties;

import com.ebusiness.config.debezium.properties.nested.DebeziumNestedProperties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

import javax.validation.Valid;

/**
 * @author zard
 * @since 2025/12/1
 */
@ConfigurationProperties(prefix = DebeziumBaseProperties.PREFIX)
@Data
public class DebeziumBaseProperties {
    public static final String PREFIX = "debezium.datasource";
    @NestedConfigurationProperty
    @Valid
    private DebeziumNestedProperties cemSlaveMysql = new DebeziumNestedProperties();

    @NestedConfigurationProperty
    @Valid
    private DebeziumNestedProperties paymentMysql = new DebeziumNestedProperties();
}
