package com.ebusiness.debezium.handler;

import com.ebusiness.debezium.DuckDBSyncService;
import com.ebusiness.debezium.model.ChangeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Order record change handler
 * 监听 order_record 表的变更并同步到 DuckDB
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class OrderRecordChangeHandler implements PayoutChangeEventHandler {

    private final DuckDBSyncService duckDBSyncService;

    @Override
    public boolean match(String tableName) {
        return tableName.equals("order_record");
    }

    @Override
    public void handle(ChangeEvent changeEvent) {
        switch (changeEvent.getOperation()) {
            case CREATE:
                handleOrderInsert(changeEvent.getAfter());
                break;
            case UPDATE:
                handleOrderUpdate(changeEvent.getBefore(), changeEvent.getAfter());
                break;
            case DELETE:
                handleOrderDelete(changeEvent.getBefore());
                break;
            case READ:
                handleOrderSnapshot(changeEvent.getAfter());
                break;
            default:
                log.warn("Unknown operation: {}", changeEvent.getOperation());
        }
    }

    private void handleOrderInsert(Map<String, Object> order) {
        Long orderId = getLong(order, "id");
        log.info("New order created: id={}, order_no={}", orderId, order.get("order_no"));
        
        if (orderId != null) {
            duckDBSyncService.syncOrderRecord(orderId);
        }
    }

    private void handleOrderUpdate(Map<String, Object> oldOrder, Map<String, Object> newOrder) {
        Long orderId = getLong(newOrder, "id");

        if (orderId != null) {
            duckDBSyncService.syncOrderRecord(orderId);
        }
    }

    private void handleOrderDelete(Map<String, Object> order) {
        Long orderId = getLong(order, "id");
        log.info("Order deleted: id={}, order_no={}", orderId, order.get("order_no"));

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

