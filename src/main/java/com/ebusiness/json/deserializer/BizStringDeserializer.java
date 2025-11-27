package com.ebusiness.json.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;

import java.io.IOException;

/**
 * @author suyh
 * @since 2024-09-13
 */
public class BizStringDeserializer extends StringDeserializer {
    private static final long serialVersionUID = 6354685803717970878L;

    public final static BizStringDeserializer instance = new BizStringDeserializer();

    /**
     * 反序列化，处理空白字符串
     */
    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        return super.deserialize(p,ctxt).trim();
    }
}
