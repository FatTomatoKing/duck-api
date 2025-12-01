package com.ebusiness.debezium.example;

import com.ebusiness.debezium.DebeziumListener;
import com.ebusiness.debezium.DuckDBSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Map;

/**
 * Order record change handler
 * 监听 order_record 表的变更并同步到 DuckDB
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderRecordChangeHandler {

    private final DebeziumListener debeziumListener;
    private final DuckDBSyncService duckDBSyncService;

    @PostConstruct
    public void init() {
        // Register handler for 'order_record' table
        debeziumListener.registerHandler("order_record", this::handleOrderChange);
        log.info("OrderRecordChangeHandler initialized");
    }

    /**
     * Handle order_record table change events
     */
    private void handleOrderChange(String operation, Map<String, Object> before, Map<String, Object> after) {
        switch (operation) {
            case "c": // INSERT
                handleOrderInsert(after);
                break;
            case "u": // UPDATE
                handleOrderUpdate(before, after);
                break;
            case "d": // DELETE
                handleOrderDelete(before);
                break;
            case "r": // SNAPSHOT
                handleOrderSnapshot(after);
                break;
            default:
                log.warn("Unknown operation: {}", operation);
        }
    }

    private void handleOrderInsert(Map<String, Object> order) {
        Long orderId = getLong(order, "id");
        log.info("New order created: id={}, order_no={}", orderId, order.get("order_no"));
        
        // Sync to DuckDB
        if (orderId != null) {
            duckDBSyncService.syncOrderRecord(orderId);
        }
    }

    private void handleOrderUpdate(Map<String, Object> oldOrder, Map<String, Object> newOrder) {
        Long orderId = getLong(newOrder, "id");
        log.info("Order updated: id={}, order_no={} (status: {} -> {})", 
                orderId,
                newOrder.get("order_no"), 
                oldOrder.get("status"), 
                newOrder.get("status"));
        
        // Sync update to DuckDB
        if (orderId != null) {
            duckDBSyncService.syncOrderRecord(orderId);
        }
    }

    private void handleOrderDelete(Map<String, Object> order) {
        Long orderId = getLong(order, "id");
        log.info("Order deleted: id={}, order_no={}", orderId, order.get("order_no"));
        
        // Sync delete to DuckDB
        if (orderId != null) {
            duckDBSyncService.deleteOrderRecord(orderId);
        }
    }

    private void handleOrderSnapshot(Map<String, Object> order) {
        Long orderId = getLong(order, "id");
        log.info("Order snapshot: id={}, order_no={}", orderId, order.get("order_no"));
        
        // Sync snapshot data to DuckDB (treat as insert)
        if (orderId != null) {
            duckDBSyncService.syncOrderRecord(orderId);
        }
    }

    /**
     * Helper method to extract Long value from Map
     */
    private Long getLong(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            log.warn("Failed to parse {} as Long: {}", key, value);
            return null;
        }
    }
}

