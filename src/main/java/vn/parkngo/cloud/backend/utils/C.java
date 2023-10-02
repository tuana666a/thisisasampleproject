package vn.parkngo.cloud.backend.utils;

import org.springframework.data.mongodb.core.query.Criteria;

import java.util.Collection;

public class C {
    public static String _id = "_id";

    public static class Id {
        public Criteria is(Object id) {
            return Criteria.where(_id).is(id);
        }

        public Criteria gt(Object value) {
            return Criteria.where(_id).gt(value);
        }

        public Criteria in(Collection<Object> values) {
            return Criteria.where(_id).in(values);
        }
    }

    public static Id id = new Id();

    public static Criteria id(Object id) {
        return Criteria.where(_id).is(id);
    }
}
