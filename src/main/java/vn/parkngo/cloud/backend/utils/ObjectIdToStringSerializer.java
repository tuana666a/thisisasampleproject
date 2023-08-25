package vn.parkngo.cloud.backend.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.bson.types.ObjectId;

import java.io.IOException;

public class ObjectIdToStringSerializer extends StdSerializer<ObjectId> {
    protected ObjectIdToStringSerializer() {
        this(null);
    }

    public ObjectIdToStringSerializer(Class<ObjectId> o) {
        super(o);
    }

    @Override
    public void serialize(ObjectId objectId, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeString(String.valueOf(objectId));
    }
}
