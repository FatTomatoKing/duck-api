package com.ebusiness.config.debezium;

import com.ebusiness.config.debezium.properties.DebeziumBaseProperties;
import com.ebusiness.config.debezium.properties.nested.DebeziumNestedProperties;
import io.debezium.config.Configuration;
import lombok.Data;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.io.File;

/**
 * Debezium configuration
 * Read all configuration from application-debezium.yaml
 */
@org.springframework.context.annotation.Configuration
@EnableConfigurationProperties(DebeziumBaseProperties.class)
@Data
public class DebeziumConfig {

    @Bean("PayoutDebeziumConfiguration")
    public Configuration payoutDebeziumConfiguration(DebeziumBaseProperties debeziumBaseProperties) {
        DebeziumNestedProperties paymentMysql = debeziumBaseProperties.getPaymentMysql();
        // Ensure offset and schema history file directories exist
        ensureDirectoryExists(paymentMysql.getOffsetStorageFileName());
        ensureDirectoryExists(paymentMysql.getSchemaHistoryInternalFileName());

        return Configuration.create()
                // Engine properties
                .with("name", paymentMysql.getName())
                .with("connector.class", paymentMysql.getConnectorClass())
                .with("offset.storage", paymentMysql.getOffsetStorage())
                .with("offset.storage.file.filename", paymentMysql.getOffsetStorageFileName())
                .with("offset.flush.interval.ms", paymentMysql.getOffsetFlushIntervalMs())
                
                // Database connection
                .with("database.hostname", paymentMysql.getDatabaseHostname())
                .with("database.port", paymentMysql.getDatabasePort())
                .with("database.user", paymentMysql.getDatabaseUser())
                .with("database.password", paymentMysql.getDatabasePassword())
                .with("database.server.id", paymentMysql.getDatabaseServerId())
                .with("database.server.name", paymentMysql.getTopicPrefix())  // v1.9 uses server.name instead of topic.prefix
                
                // Schema history (v1.9 uses different property names)
                .with("database.history", paymentMysql.getSchemaHistoryInternal())
                .with("database.history.file.filename", paymentMysql.getSchemaHistoryInternalFileName())
                
                // Include lists (v1.9 uses whitelist instead of include.list)
                .with("database.whitelist", paymentMysql.getDatabaseIncludeList())
                .with("table.whitelist", paymentMysql.getTableIncludeList())
                
                // Snapshot mode
                .with("snapshot.mode", paymentMysql.getSnapshotMode())
                
                // Additional settings
                .with("include.schema.changes", "false")
                .build();
    }

    @Bean("CemDebeziumConfiguration")
    public Configuration cemDebeziumConfiguration(DebeziumBaseProperties debeziumBaseProperties) {
        DebeziumNestedProperties cemSlaveMysql = debeziumBaseProperties.getCemSlaveMysql();
        // Ensure offset and schema history file directories exist
        ensureDirectoryExists(cemSlaveMysql.getOffsetStorageFileName());
        ensureDirectoryExists(cemSlaveMysql.getSchemaHistoryInternalFileName());

        return Configuration.create()
                // Engine properties
                .with("name", cemSlaveMysql.getName())
                .with("connector.class", cemSlaveMysql.getConnectorClass())
                .with("offset.storage", cemSlaveMysql.getOffsetStorage())
                .with("offset.storage.file.filename", cemSlaveMysql.getOffsetStorageFileName())
                .with("offset.flush.interval.ms", cemSlaveMysql.getOffsetFlushIntervalMs())

                // Database connection
                .with("database.hostname", cemSlaveMysql.getDatabaseHostname())
                .with("database.port", cemSlaveMysql.getDatabasePort())
                .with("database.user", cemSlaveMysql.getDatabaseUser())
                .with("database.password", cemSlaveMysql.getDatabasePassword())
                .with("database.server.id", cemSlaveMysql.getDatabaseServerId())
                .with("database.server.name", cemSlaveMysql.getTopicPrefix())  // v1.9 uses server.name instead of topic.prefix

                // Schema history (v1.9 uses different property names)
                .with("database.history", cemSlaveMysql.getSchemaHistoryInternal())
                .with("database.history.file.filename", cemSlaveMysql.getSchemaHistoryInternalFileName())

                // Include lists (v1.9 uses whitelist instead of include.list)
                .with("database.whitelist", cemSlaveMysql.getDatabaseIncludeList())
                .with("table.whitelist", cemSlaveMysql.getTableIncludeList())

                // Snapshot mode
                .with("snapshot.mode", cemSlaveMysql.getSnapshotMode())

                // Additional settings
                .with("include.schema.changes", "false")
                .build();
    }


    /**
     * Ensure parent directory exists for file path
     */
    private void ensureDirectoryExists(String filePath) {
        if (filePath != null && !filePath.isEmpty()) {
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
        }
    }
}

