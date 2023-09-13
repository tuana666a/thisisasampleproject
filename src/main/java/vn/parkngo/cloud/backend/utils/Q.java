package vn.parkngo.cloud.backend.utils;

import org.springframework.data.mongodb.core.query.Query;

public class Q {

    public static Query id(Object id) {
        return new Query(C.id(id));
    }
}
