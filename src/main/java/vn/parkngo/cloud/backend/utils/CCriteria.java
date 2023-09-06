package vn.parkngo.cloud.backend.utils;

import org.springframework.data.mongodb.core.query.Criteria;

public class CCriteria {
    public static Criteria idIs(Object id) {
        return Criteria.where("_id").is(id);
    }
}
