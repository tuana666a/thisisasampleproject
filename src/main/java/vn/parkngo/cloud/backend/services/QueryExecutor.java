package vn.parkngo.cloud.backend.services;

import com.tuana9a.spring.data.mongodb.CriteriaPart;
import com.tuana9a.spring.data.mongodb.Opts;
import com.tuana9a.spring.data.mongodb.SortPart;
import com.tuana9a.spring.data.mongodb.ToolBox;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.*;
import java.util.stream.Collectors;

public class QueryExecutor<T> {
    private final MongoTemplate mongoTemplate;
    private final Class<T> klass;
    private final Set<String> dropKeys;
    private final Collection<CriteriaPart> laterCriteriaParts;
    private Collection<String> queries;
    private Collection<String> sorts;
    private int page;
    private int size;
    private Opts opts;

    public QueryExecutor(MongoTemplate mongoTemplate, Class<T> klass) {
        this.mongoTemplate = mongoTemplate;
        this.klass = klass;
        this.opts = new Opts();
        this.queries = new LinkedList<>();
        this.sorts = new LinkedList<>();
        this.page = 0;
        this.size = 0;
        this.dropKeys = new HashSet<>();
        this.laterCriteriaParts = new LinkedList<>();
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

    public QueryExecutor<T> addCriteriaPart(CriteriaPart part) {
        this.laterCriteriaParts.add(part);
        return this;
    }

    public QueryExecutor<T> addCriteriaPart(String key, String op, Object value) {
        this.laterCriteriaParts.add(new CriteriaPart(key, op, value));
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

    public QueryExecutor<T> opts(Opts opts) {
        this.opts = opts;
        return this;
    }

    public Criteria buildCriteria() {
        List<CriteriaPart> criteriaParts = this.queries
                .stream()
                .map(x -> ToolBox.buildCriteriaPart(x, opts))
                .filter(x -> !x.isError && !this.dropKeys.contains(x.getKey()))
                .collect(Collectors.toList());
        criteriaParts.addAll(laterCriteriaParts);
        Criteria criteria = ToolBox.buildCriteria(criteriaParts, opts);
        return criteria;
    }

    public Sort buildSort() {
        List<SortPart> sortParts = this.sorts
                .stream()
                .map(ToolBox::buildSortPart)
                .filter(x -> !x.isError && !this.dropKeys.contains(x.getKey()))
                .collect(Collectors.toList());
        Sort sort = ToolBox.buildSort(sortParts);
        return sort;
    }

    public Pageable buildPageable() {
        Pageable pageable = ToolBox.buildPageable(this.page, this.size);
        return pageable;
    }

    public List<T> find() {
        Criteria criteria = this.buildCriteria();
        Sort sort = this.buildSort();
        Pageable pageable = this.buildPageable();
        return mongoTemplate.find(new Query(criteria).with(sort).with(pageable), this.klass);
    }
}
