package com.ebusiness.debezium.handler;

import com.ebusiness.debezium.model.ChangeEvent;

/**
 * Interface for handling table change events
 */
public interface PayoutChangeEventHandler {

    boolean match(String tableName);
    
    /**
     * Handle change event
     * 
     * @param changeEvent change event object
     */
    void handle(ChangeEvent changeEvent);
}

