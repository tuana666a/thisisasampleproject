package vn.parkngo.cloud.backend.utils;

import org.springframework.data.mongodb.core.query.Criteria;

public class C {
    public static String _id = "_id";

    public static class Id {
        public Criteria is(Object id) {
            return Criteria.where(_id).is(id);
        }

        public Criteria gt(Object value) {
            return Criteria.where(_id).gt(value);
        }
    }

    public static Id id = new Id();

    public static Criteria id(Object id) {
        return Criteria.where(_id).is(id);
    }
}
