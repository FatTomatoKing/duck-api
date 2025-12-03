package com.ebusiness.debezium.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * Debezium operation type enum
 */
@Getter
public enum OperationType {
    
    /**
     * CREATE - Insert operation
     */
    CREATE("c", "CREATE"),
    
    /**
     * UPDATE - Update operation
     */
    UPDATE("u", "UPDATE"),
    
    /**
     * DELETE - Delete operation
     */
    DELETE("d", "DELETE"),
    
    /**
     * READ - Snapshot read operation
     */
    READ("r", "READ");
    
    /**
     * Operation code from Debezium
     */
    private final String code;
    
    /**
     * Operation name
     */
    private final String name;
    
    OperationType(String code, String name) {
        this.code = code;
        this.name = name;
    }
    
    /**
     * Get code for JSON serialization
     */
    @JsonValue
    public String getCode() {
        return code;
    }
    
    /**
     * Parse from code for JSON deserialization
     */
    @JsonCreator
    public static OperationType fromCode(String code) {
        if (code == null) {
            return null;
        }
        
        for (OperationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        
        throw new IllegalArgumentException("Unknown operation type code: " + code);
    }
    
    /**
     * Check if is CREATE operation
     */
    public boolean isCreate() {
        return this == CREATE;
    }
    
    /**
     * Check if is UPDATE operation
     */
    public boolean isUpdate() {
        return this == UPDATE;
    }
    
    /**
     * Check if is DELETE operation
     */
    public boolean isDelete() {
        return this == DELETE;
    }
    
    /**
     * Check if is READ operation
     */
    public boolean isRead() {
        return this == READ;
    }
}

