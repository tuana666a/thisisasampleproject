package vn.parkngo.cloud.backend.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class ToStringSerializer extends StdSerializer<Object> {
    protected ToStringSerializer() {
        this(null);
    }

    public ToStringSerializer(Class<Object> o) {
        super(o);
    }

    @Override
    public void serialize(Object o, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeString(String.valueOf(o));
    }
}
