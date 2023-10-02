package vn.parkngo.cloud.backend.utils;

import org.springframework.data.mongodb.core.query.Query;

import java.util.Collection;

public class Q {
    public static class Id {
        public Query in(Collection<Object> values) {
            return new Query(C.id.in(values));
        }
    }

    public static Id id = new Id();

    public static Query id(Object id) {
        return new Query(C.id(id));
    }
}
