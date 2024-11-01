package vn.parkngo.cloud.backend.utils;

import java.util.LinkedHashMap;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtils {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String toJson(Object o) throws JsonProcessingException {
        return mapper.writeValueAsString(o);
    }

    public static <T> T read(String input, Class<T> klass) throws JsonProcessingException {
        return mapper.readValue(input, klass);
    }

    public static <T> T convert(LinkedHashMap<String, ?> raw, Class<T> klass) {
        return mapper.convertValue(raw, klass);
    }
}
