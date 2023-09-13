package vn.parkngo.cloud.backend.utils;

import org.springframework.data.mongodb.core.query.Criteria;

public class C {
    public static Criteria id(Object id) {
        return Criteria.where("_id").is(id);
    }
}
