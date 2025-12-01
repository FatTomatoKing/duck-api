package com.ebusiness.config.datasource.properties;

import com.baomidou.dynamic.datasource.provider.DynamicDataSourceProvider;
import com.ebusiness.config.datasource.HikariDataSourcePlus;
import com.ebusiness.constant.DataSourceEnums;
import lombok.Data;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationInitializer;
import org.springframework.boot.autoconfigure.flyway.FlywayProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import javax.validation.Valid;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * @author suyh
 * @since 2024-03-20
 */
@ConfigurationProperties(prefix = "spring.datasource")
@Data
@Validated
public class DynamicDataSourceProviderProperties implements DynamicDataSourceProvider {
    @Valid
    private final Map<DataSourceEnums, HikariDataSourcePlus> hikari = new HashMap<>();

    @PostConstruct
    public void init() throws Exception {
        // 兼容配置项
        // 目前暂时只用到了，从库。
        // HikariDataSourcePlus cemMaster = hikari.get(DataSourceEnums.CEM_MASTER_MYSQL);
        // if (cemMaster == null || !StringUtils.hasText(cemMaster.getJdbcUrl())) {
        //     HikariDataSourcePlus cemHistory = hikari.get(DataSourceEnums.CDS_MYSQL);
        //     cemMaster = cemHistory;
        //     hikari.put(DataSourceEnums.CEM_MASTER_MYSQL, cemMaster);
        // }

        // 兼容配置项
        HikariDataSourcePlus cemSlave = hikari.get(DataSourceEnums.CEM_SLAVE_MYSQL);
        if (cemSlave == null || cemSlave.getJdbcUrl() == null) {
            cemSlave = hikari.get(DataSourceEnums.CDS_SLAVE_MYSQL);
            // if (cemSlave == null || !StringUtils.hasText(cemSlave.getJdbcUrl())) {
            //     cemSlave = cemMaster;
            // }
            // HikariDataSourcePlus cemMaster = hikari.get(DataSourceEnums.CEM_MASTER_MYSQL);
            hikari.put(DataSourceEnums.CEM_SLAVE_MYSQL, cemSlave); // 没有配置从库，则与主库使用相同的数据库
        }

        // 删除过期的配置项
        // hikari.remove(DataSourceEnums.CDS_MYSQL);
        hikari.remove(DataSourceEnums.CDS_SLAVE_MYSQL);

        Collection<HikariDataSourcePlus> hikariDataSourcePluses = hikari.values();
        for (HikariDataSourcePlus ds : hikariDataSourcePluses) {
            doFlyway(ds);
        }
        attachPayoutMySQL();
    }

    private void doFlyway(HikariDataSourcePlus ds) throws Exception {
        FlywayProperties flywayProperties = ds.getFlyway();
        if (!flywayProperties.isEnabled()) {
            return;
        }

        String[] locations = flywayProperties.getLocations().toArray(new String[0]);
        FluentConfiguration cdsWebFlywayConfig = new FluentConfiguration();
        cdsWebFlywayConfig.baselineOnMigrate(true)
                .dataSource(ds)
                .locations(locations)
                .table(flywayProperties.getTable())
                .validateOnMigrate(flywayProperties.isValidateOnMigrate())
                .ignoreFutureMigrations(flywayProperties.isIgnoreFutureMigrations())
                .outOfOrder(flywayProperties.isOutOfOrder());
        Flyway cdsWebFlyway = cdsWebFlywayConfig.load();
        FlywayMigrationInitializer flywayMigrationInitializer = new FlywayMigrationInitializer(cdsWebFlyway, null);
        flywayMigrationInitializer.afterPropertiesSet();
    }

    @Override
    public synchronized Map<String, DataSource> loadDataSources() {
        Map<String, DataSource> map = new HashMap<>();
        hikari.forEach((k, v) -> map.put(k.getCode(), v));
        return map;
    }

    /**
     * Attach MySQL data source to DuckDB
     */
    private void attachPayoutMySQL() throws SQLException {
        // Install and load MySQL extension
        HikariDataSourcePlus hikariDataSourcePlus = hikari.get(DataSourceEnums.STATISTICAL_ANALYSIS_DUCK);
        Connection duckConnection = hikariDataSourcePlus.getConnection();
        duckConnection.createStatement().execute("INSTALL mysql");
        duckConnection.createStatement().execute("LOAD mysql");

        // Get MySQL connection info
        HikariDataSourcePlus paymentDs = hikari.get(DataSourceEnums.PAYMENT_MYSQL);
        String[] hostPort = extractHostAndPort(paymentDs.getJdbcUrl());
        String mysqlHost = hostPort[0];
        String mysqlPort = hostPort[1];
        String mysqlDatabase = extractDatabase(paymentDs.getJdbcUrl());

        // Attach MySQL
        String attachSql = String.format(
                "ATTACH 'host=%s port=%s database=%s user=%s password=%s' AS mysql_db (TYPE MYSQL, READ_ONLY)",
                mysqlHost,
                mysqlPort,
                mysqlDatabase,
                paymentDs.getUsername(),
                paymentDs.getPassword()
        );

        duckConnection.createStatement().execute(attachSql);
    }

    /**
     * Extract host and port from JDBC URL
     * @return [0]=host, [1]=port
     */
    private String[] extractHostAndPort(String jdbcUrl) {
        // jdbc:mysql://192.168.8.38:3306/perf_payout_cem?...
        String cleaned = jdbcUrl.replace("jdbc:mysql://", "");
        String[] parts = cleaned.split("/");
        String hostPort = parts[0]; // 192.168.8.38:3306

        // Split host and port
        String[] hostPortArray = hostPort.split(":");
        if (hostPortArray.length == 2) {
            return new String[]{hostPortArray[0], hostPortArray[1]};
        } else {
            // No port specified, use default 3306
            return new String[]{hostPortArray[0], "3306"};
        }
    }

    /**
     * Extract database name from JDBC URL
     */
    private String extractDatabase(String jdbcUrl) {
        // jdbc:mysql://192.168.8.38:3306/perf_payout_cem?...
        String cleaned = jdbcUrl.replace("jdbc:mysql://", "");
        String[] parts = cleaned.split("/");
        if (parts.length > 1) {
            String dbPart = parts[1];
            return dbPart.split("\\?")[0]; // perf_payout_cem
        }
        return "payment";
    }
}
