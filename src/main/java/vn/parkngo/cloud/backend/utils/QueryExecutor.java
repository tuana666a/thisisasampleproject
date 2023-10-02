package vn.parkngo.cloud.backend.utils;

import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import org.springframework.data.mongodb.core.MongoTemplate;

public class QueryExecutor<T> {
    private QueryResolver resolver;

    public QueryExecutor(MongoTemplate mongoTemplate, Class<T> klass) {
    }
}
