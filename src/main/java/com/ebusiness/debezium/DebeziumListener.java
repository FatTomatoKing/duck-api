package com.ebusiness.debezium;

import io.debezium.config.Configuration;
import io.debezium.embedded.Connect;
import io.debezium.engine.DebeziumEngine;
import io.debezium.engine.RecordChangeEvent;
import io.debezium.engine.format.ChangeEventFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.connect.data.Field;
import org.apache.kafka.connect.data.Struct;
import org.apache.kafka.connect.source.SourceRecord;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Debezium listener to handle database change events
 */
@Component
@Slf4j
public class DebeziumListener {

    private final Configuration payoutDebeziumConfiguration;

    public DebeziumListener(
            @Qualifier("PayoutDebeziumConfiguration") Configuration payoutDebeziumConfiguration) {
        this.payoutDebeziumConfiguration = payoutDebeziumConfiguration;
    }

    private DebeziumEngine<RecordChangeEvent<SourceRecord>> engine;
    private ExecutorService executor;
    private final Map<String, ChangeHandler> handlers = new HashMap<>();

    @PostConstruct
    public void start() {
        this.engine = DebeziumEngine.create(ChangeEventFormat.of(Connect.class))
                .using(payoutDebeziumConfiguration.asProperties())
                .notifying(this::handleChangeEvent)
                .build();

        this.executor = Executors.newSingleThreadExecutor();
        this.executor.execute(engine);
        
        log.info("Debezium engine started successfully");
    }

    @PreDestroy
    public void stop() throws Exception {
        if (engine != null) {
            engine.close();
        }
        if (executor != null) {
            executor.shutdown();
            boolean terminationResult = executor.awaitTermination(5, TimeUnit.SECONDS);
            log.info("Debezium engine stopped : {}", terminationResult);
        }
    }

    /**
     * Handle change events from database
     */
    private void handleChangeEvent(RecordChangeEvent<SourceRecord> event) {
        SourceRecord record = event.record();
        
        if (record.value() == null) {
            return;
        }

        try {
            Struct value = (Struct) record.value();
            
            // Extract operation type
            String operation = value.getString("op");
            
            // Extract source info (database, table, etc.)
            Struct source = value.getStruct("source");
            String database = source.getString("db");
            String table = source.getString("table");
            
            // Extract before and after data
            Map<String, Object> before = extractData(value.getStruct("before"));
            Map<String, Object> after = extractData(value.getStruct("after"));
            
            log.info("Received change event - DB: {}, Table: {}, Operation: {}", 
                    database, table, operation);
            
            // Call registered handler if exists
            if (handlers.containsKey(table)) {
                handlers.get(table).handle(operation, before, after);
            } else {
                // Default handler - just log
                handleDefault(operation, table, before, after);
            }
            
        } catch (Exception e) {
            log.error("Error processing change event", e);
        }
    }

    /**
     * Extract data from Struct to Map
     */
    private Map<String, Object> extractData(Struct struct) {
        if (struct == null) {
            return null;
        }
        
        Map<String, Object> data = new HashMap<>();
        for (Field field : struct.schema().fields()) {
            data.put(field.name(), struct.get(field));
        }
        return data;
    }

    /**
     * Default handler - just log the change
     */
    private void handleDefault(
            String operation, String table, Map<String, Object> before, Map<String, Object> after) {
        switch (operation) {
            case "c": // CREATE
                log.info("INSERT into {}: {}", table, after);
                break;
            case "u": // UPDATE
                log.info("UPDATE {}: {} -> {}", table, before, after);
                break;
            case "d": // DELETE
                log.info("DELETE from {}: {}", table, before);
                break;
            case "r": // READ (snapshot)
                log.info("SNAPSHOT {}: {}", table, after);
                break;
            default:
                log.warn("Unknown operation: {}", operation);
        }
    }

    /**
     * Register custom handler for specific table
     * 
     * @param tableName table name
     * @param handler custom handler
     */
    public void registerHandler(String tableName, ChangeHandler handler) {
        handlers.put(tableName, handler);
        log.info("Registered handler for table: {}", tableName);
    }

    /**
     * Functional interface for change handlers
     */
    @FunctionalInterface
    public interface ChangeHandler {
        /**
         * Handle database change event
         * 
         * @param operation c=CREATE, u=UPDATE, d=DELETE, r=READ
         * @param before data before change (null for INSERT)
         * @param after data after change (null for DELETE)
         */
        void handle(String operation, Map<String, Object> before, Map<String, Object> after);
    }
}

