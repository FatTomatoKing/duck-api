package com.ebusiness.debezium.example;

import com.ebusiness.debezium.DebeziumListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Map;

/**
 * Order record change handler
 * 监听 order_record 表的变更
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderRecordChangeHandler {

    private final DebeziumListener debeziumListener;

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
        log.info("New order created: {}", order.get("order_no"));
        
        // TODO: Add your business logic here
        // e.g., send notification, sync to cache, etc.
    }

    private void handleOrderUpdate(Map<String, Object> oldOrder, Map<String, Object> newOrder) {
        log.info("Order updated: {}, Old={}, New={}", 
                newOrder.get("order_no"), oldOrder, newOrder);
        
        // TODO: Add your business logic here
        // e.g., update cache, send event, etc.
    }

    private void handleOrderDelete(Map<String, Object> order) {
        log.info("Order deleted: {}", order.get("order_no"));
        
        // TODO: Add your business logic here
        // e.g., cleanup related data, etc.
    }

    private void handleOrderSnapshot(Map<String, Object> order) {
        log.info("Order snapshot: {}", order.get("order_no"));
        
        // TODO: Handle initial snapshot if needed
    }
}

