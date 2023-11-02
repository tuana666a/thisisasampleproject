package vn.parkngo.cloud.backend;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;

public class ObjectMapperTests {
    @Test
    public void t() {
        ObjectMapper mapper = new ObjectMapper();
        LinkedHashMap<String, Object> input = new LinkedHashMap<>();
        input.put("a", "aaaa");
        input.put("b", 1);
        input.put("d", 2);
        A a = mapper.convertValue(input, A.class);
        Assertions.assertEquals(a.a, "aaaa");
        Assertions.assertEquals(a.b, 1);
        Assertions.assertNull(a.c);
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class A {
        private String a;
        private Integer b;
        private Long c;
    }
}
