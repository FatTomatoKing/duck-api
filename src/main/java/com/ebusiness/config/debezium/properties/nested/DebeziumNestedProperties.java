package com.ebusiness.config.debezium.properties.nested;

import lombok.Data;

/**
 * @author zard
 * @since 2025/12/1
 */
@Data
public class DebeziumNestedProperties {
    // 连接器名称
    private String name;
    private String connectorClass;
    private String offsetStorage;
    private String offsetStorageFileName;
    private String offsetFlushIntervalMs;

    // Database connection
    private String databaseHostname;
    private String databasePort;
    private String databaseUser;
    private String databasePassword;
    private String databaseServerId;
    private String topicPrefix;

    // Schema history
    private String schemaHistoryInternal;
    private String schemaHistoryInternalFileName;

    // Monitor settings
    private String databaseIncludeList;
    private String tableIncludeList;

    // Snapshot mode: initial, schema_only, never
    private String snapshotMode;
}
