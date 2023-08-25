package vn.parkngo.cloud.backend.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtils<T> {
    private String json;
    private T object;
    private Class<T> klass;

    public static JsonUtils<?> from(String input) {
        return new JsonUtils<>().json(input);
    }

    public static <T1> JsonUtils<T1> from(T1 input) {
        return new JsonUtils<T1>().object(input);
    }

    public JsonUtils<T> object(T o) {
        this.object = o;
        return this;
    }

    public JsonUtils<T> json(String json) {
        this.json = json;
        return this;
    }

    public JsonUtils<T> klass(Class<T> klass) {
        this.klass = klass;
        return this;
    }

    public <T2> T2 to(Class<T2> klass) throws JsonProcessingException {
        return new ObjectMapper().readValue(json, klass);
    }

    public T toObject() throws JsonProcessingException {
        return new ObjectMapper().readValue(json, klass);
    }

    public String toJson() throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(object);
    }
}
