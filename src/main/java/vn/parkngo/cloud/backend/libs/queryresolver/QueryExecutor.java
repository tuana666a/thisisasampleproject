package vn.parkngo.cloud.backend.libs.queryresolver;

import com.mongodb.client.result.DeleteResult;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;

import java.util.List;

public class QueryExecutor<T> {
    public static MongoTemplate DEFAULT_TEMPLATE;

    private final Class<T> klass;
    private MongoTemplate mongoTemplate;
    private QueryBuilder builder;

    public QueryExecutor(Class<T> klass) {
        this.klass = klass;
        this.mongoTemplate = DEFAULT_TEMPLATE;
    }

    public QueryExecutor<T> template(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
        return this;
    }

    public QueryExecutor<T> builder(QueryBuilder builder) {
        this.builder = builder;
        return this;
    }

    public List<T> find() throws QueryResolverException {
        Criteria criteria = this.builder.criteria();
        Sort sort = this.builder.sort();
        Pageable pageable = this.builder.pageable();
        return mongoTemplate.find(new Query(criteria).with(pageable).with(sort), klass);
    }

    public long delete() throws QueryResolverException {
        Criteria criteria = this.builder.criteria();
        DeleteResult result = mongoTemplate.remove(new Query(criteria), klass);
        return result.getDeletedCount();
    }
}
