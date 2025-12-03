package com.ebusiness.debezium;

import com.ebusiness.debezium.handler.PayoutChangeEventHandler;
import com.ebusiness.debezium.model.ChangeEvent;
import com.ebusiness.util.JsonUtils;
import io.debezium.config.Configuration;
import io.debezium.embedded.Connect;
import io.debezium.engine.DebeziumEngine;
import io.debezium.engine.RecordChangeEvent;
import io.debezium.engine.format.ChangeEventFormat;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.connect.data.Field;
import org.apache.kafka.connect.data.Struct;
import org.apache.kafka.connect.source.SourceRecord;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.util.HashMap;
import java.util.List;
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
    private final List<PayoutChangeEventHandler> handlers;
    private final DebeziumEngine<RecordChangeEvent<SourceRecord>> engine;
    private final ExecutorService executor;


    public DebeziumListener(
            @Qualifier("PayoutDebeziumConfiguration") Configuration payoutDebeziumConfiguration,
            List<PayoutChangeEventHandler> handlers) {
        log.info("Total {} table handlers registered", handlers.size());
        this.handlers = handlers;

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
            Struct struct = (Struct) record.value();
            ChangeEvent changeEvent = JsonUtils.deserialize(structToJson(struct), ChangeEvent.class);
            
            if (changeEvent == null || changeEvent.getSource() == null) {
                log.warn("Failed to parse change event");
                return;
            }
            
            String tableName = changeEvent.getSource().getTable();

            for (PayoutChangeEventHandler handler : handlers) {
                if (handler.match(tableName)){
                    handler.handle(changeEvent);
                }
            }
            
        } catch (Exception e) {
            log.error("Error processing change event", e);
        }
    }

    /**
     * Convert Struct to JSON string
     */
    private String structToJson(Struct struct) {
        if (struct == null) {
            return null;
        }

        Map<String, Object> data = new HashMap<>();
        for (Field field : struct.schema().fields()) {
            Object fieldValue = struct.get(field);
            if (fieldValue instanceof Struct) {
                data.put(field.name(), structToMap((Struct) fieldValue));
            } else {
                data.put(field.name(), fieldValue);
            }
        }
        return JsonUtils.serializable(data);
    }

    /**
     * Convert Struct to Map recursively
     */
    private Map<String, Object> structToMap(Struct struct) {
        if (struct == null) {
            return null;
        }

        Map<String, Object> data = new HashMap<>();
        for (Field field : struct.schema().fields()) {
            Object fieldValue = struct.get(field);
            if (fieldValue instanceof Struct) {
                data.put(field.name(), structToMap((Struct) fieldValue));
            } else {
                data.put(field.name(), fieldValue);
            }
        }
        return data;
    }
}


