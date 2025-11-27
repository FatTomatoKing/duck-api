package com.ebusiness.json.serialize;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.springframework.util.ReflectionUtils;

import java.io.IOException;
import java.lang.reflect.Field;

/**
 * @author zard
 * @since 2025/8/27
 */
public class EnumValueSerializer extends StdSerializer<Enum> {
    public EnumValueSerializer() {
        super(Enum.class);
    }

    @Override
    public void serialize(Enum value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        try {
            Field[] fields = value.getClass().getDeclaredFields();
            for (Field field : fields) {
                if (field.isAnnotationPresent(EnumValue.class)) {
                    ReflectionUtils.makeAccessible(field);
                    Object enumValue = ReflectionUtils.getField(field, value);
                    gen.writeObject(enumValue);
                    return;
                }
            }
            gen.writeString(value.name());
        } catch (Exception e) {
            gen.writeString(value.name());
        }
    }
}
