package com.ebusiness.debezium;

import com.ebusiness.config.datasource.properties.DynamicDataSourceProviderProperties;
import com.ebusiness.constant.DataSourceEnums;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DuckDB incremental sync service
 * Use DuckDB MySQL extension to sync data from MySQL to DuckDB
 */
@Service
@Slf4j
public class DuckDBSyncService {

    private final Connection duckConnection;

    public DuckDBSyncService(DynamicDataSourceProviderProperties dynamicDataSourceProviderProperties) throws SQLException {
        duckConnection = dynamicDataSourceProviderProperties.getHikari()
                .get(DataSourceEnums.STATISTICAL_ANALYSIS_DUCK)
                .getConnection();
    }

    /**
     * Sync order_record insert/update event to DuckDB
     */
    public synchronized void syncOrderRecord(Long orderId) {
        try {
            // Use INSERT OR REPLACE to handle both insert and update
            String sql = "INSERT OR REPLACE INTO order_analytics " +
                    "SELECT " +
                    "    id, order_no, merchant_id, merchant_order_no, amount, merchant_amount, " +
                    "    fee, status, dates, created, updated, finish_time, platform, " +
                    "    upi, pnum, code, account_no, ifsc, bank_name, utr, " +
                    "    CAST(order_type AS VARCHAR) as order_type " +
                    "FROM mysql_db.order_record " +
                    "WHERE id = " + orderId;
            
            int affected = duckConnection.createStatement().executeUpdate(sql);
            log.debug("Synced order to DuckDB: id={}, affected={}", orderId, affected);
            
        } catch (SQLException e) {
            log.error("Failed to sync order {} to DuckDB", orderId, e);
        }
    }

    /**
     * Sync order_record delete event to DuckDB
     */
    public synchronized void deleteOrderRecord(Long orderId) {
        try {
            String sql = "DELETE FROM order_analytics WHERE id = " + orderId;
            int affected = duckConnection.createStatement().executeUpdate(sql);
            log.debug("Deleted order from DuckDB: id={}, affected={}", orderId, affected);
            
        } catch (SQLException e) {
            log.error("Failed to delete order {} from DuckDB", orderId, e);
        }
    }
}

