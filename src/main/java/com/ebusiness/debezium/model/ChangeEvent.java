package com.ebusiness.debezium.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * Debezium change event model
 */
@Data
public class ChangeEvent {
    
    /**
     * Operation type
     */
    @JsonProperty("op")
    private OperationType operation;
    
    /**
     * Source information
     */
    @JsonProperty("source")
    private Source source;
    
    /**
     * Data before change (null for INSERT)
     */
    @JsonProperty("before")
    private Map<String, Object> before;
    
    /**
     * Data after change (null for DELETE)
     */
    @JsonProperty("after")
    private Map<String, Object> after;
    
    /**
     * Timestamp in milliseconds
     */
    @JsonProperty("ts_ms")
    private Long timestamp;
    
    /**
     * Source information model
     */
    @Data
    public static class Source {
        
        /**
         * Database name
         */
        @JsonProperty("db")
        private String database;
        
        /**
         * Table name
         */
        @JsonProperty("table")
        private String table;
        
        /**
         * Server name
         */
        @JsonProperty("name")
        private String serverName;
        
        /**
         * Timestamp in milliseconds
         */
        @JsonProperty("ts_ms")
        private Long timestamp;
    }
}

