package vn.parkngo.cloud.backend.services;

import com.mongodb.client.result.DeleteResult;
import com.tuana9a.spring.mongo.qrisolver.configs.Config;
import com.tuana9a.spring.mongo.qrisolver.errors.Error;
import com.tuana9a.spring.mongo.qrisolver.resolvers.CriteriaResolver;
import com.tuana9a.spring.mongo.qrisolver.resolvers.PageableResolver;
import com.tuana9a.spring.mongo.qrisolver.resolvers.SortResolver;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import vn.parkngo.cloud.backend.exceptions.SafeException;

import java.util.*;

public class QueryExecutor<T> {
    private final MongoTemplate mongoTemplate;
    private final Class<T> klass;
    private final String collectionName;
    private final Set<String> dropKeys;
    private Collection<String> queries;
    private Collection<String> sorts;
    private int page;
    private int size;

    public QueryExecutor(MongoTemplate mongoTemplate, Class<T> klass, String collectionName) {
        this.mongoTemplate = mongoTemplate;
        this.klass = klass;
        this.queries = new LinkedList<>();
        this.sorts = new LinkedList<>();
        this.page = 0;
        this.size = 0;
        this.dropKeys = new HashSet<>();
        this.collectionName = collectionName;
    }

    public QueryExecutor(MongoTemplate mongoTemplate, Class<T> klass) {
        this(mongoTemplate, klass, mongoTemplate.getCollectionName(klass));
    }

    public static Criteria resolveCriteria(Collection<String> queries) throws SafeException {
        try {
            // TODO: support drop keys, add keys
            return CriteriaResolver.resolve(String.join(Config.DELIMITER, queries));
        } catch (Error error) {
            throw new SafeException(error.getMessage());
        }
    }

    public static Sort resolveSort(Collection<String> sorts) throws SafeException {
        try {
            // TODO: support drop keys
            return SortResolver.resolve(String.join(Config.DELIMITER, sorts));
        } catch (Error error) {
            throw new SafeException(error.getMessage());
        }
    }

    public static Pageable resolvePageable(int page, int size) {
        return PageableResolver.resolve(page, size);
    }

    public QueryExecutor<T> queries(Collection<String> queries) {
        this.queries = queries;
        return this;
    }

    public QueryExecutor<T> sorts(Collection<String> sorts) {
        this.sorts = sorts;
        return this;
    }

    public QueryExecutor<T> addDropKey(String... keys) {
        this.dropKeys.addAll(Arrays.asList(keys));
        return this;
    }

    public QueryExecutor<T> addQuery(String key, String op, Object value) {
        this.queries.add(key + op + value);
        return this;
    }

    public QueryExecutor<T> page(int page) {
        this.page = page;
        return this;
    }

    public QueryExecutor<T> size(int size) {
        this.size = size;
        return this;
    }

    public List<T> find() throws SafeException {
        Criteria criteria = resolveCriteria(this.queries);
        Sort sort = resolveSort(this.sorts);
        Pageable pageable = PageableResolver.resolve(page, size);
        return mongoTemplate.find(new Query(criteria).with(sort).with(pageable), this.klass, this.collectionName);
    }

    public DeleteResult delete() throws SafeException {
        Criteria criteria = resolveCriteria(this.queries);
        return mongoTemplate.remove(new Query(criteria), this.klass, this.collectionName);
    }
}
