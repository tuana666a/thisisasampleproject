package vn.parkngo.cloud.backend.utils;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.query.Query;

public class QQuery {
    public static Query idIs(Object id) {
        return new Query(CCriteria.idIs(id));
    }
}
