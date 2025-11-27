package com.ebusiness.mp.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

@Component
public class MetaObjectFieldHandler implements MetaObjectHandler {

    private static final String CREATED_FIELDS = "created";

    private static final String UPDATED_FIELDS = "updated";

    @Override
    public void insertFill(MetaObject metaObject) {
        // 先判断是否有created字段，有才填充. 防止在insert时，手动设置了created字段
        fillCreatedField(metaObject);
        fillUpdatedField(metaObject);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        fillUpdatedField(metaObject);
    }

    private void fillCreatedField(MetaObject metaObject) {
        // 先判断是否有created字段，有才填充
        if (metaObject.hasSetter(CREATED_FIELDS)) {
            if (metaObject.getGetterType(CREATED_FIELDS) == LocalDateTime.class) {
                this.strictInsertFill(metaObject, CREATED_FIELDS, LocalDateTime.class, LocalDateTime.now());
            } else if (metaObject.getGetterType(CREATED_FIELDS) == Date.class) {
                this.strictInsertFill(metaObject, CREATED_FIELDS, Date.class, new Date());
            } else if (metaObject.getGetterType(CREATED_FIELDS) == Instant.class) {
                this.strictInsertFill(metaObject, CREATED_FIELDS, Instant.class, Instant.now());
            }
        }
    }

    private void fillUpdatedField(MetaObject metaObject) {
        // 先判断是否有updated字段，有才填充
        if (metaObject.hasSetter(UPDATED_FIELDS)) {
            if (metaObject.getGetterType(UPDATED_FIELDS) == LocalDateTime.class) {
                this.strictUpdateFill(metaObject, UPDATED_FIELDS, LocalDateTime.class, LocalDateTime.now());
            } else if (metaObject.getGetterType(UPDATED_FIELDS) == Date.class) {
                this.strictUpdateFill(metaObject, UPDATED_FIELDS, Date.class, new Date());
            } else if (metaObject.getGetterType(UPDATED_FIELDS) == Instant.class) {
                this.strictUpdateFill(metaObject, UPDATED_FIELDS, Instant.class, Instant.now());
            }
        }
    }

}
