package vn.parkngo.cloud.backend.libs.queryresolver;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.CriteriaOperationNotSupported;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryPatternNotMatchException;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.SortOperationNotSupported;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.SortPatternNotMatchException;

import java.util.*;
import java.util.stream.Collectors;

public class QueryBuilder {
    protected final Collection<CriteriaBuilder> andCriteriaBuilders = new LinkedList<>();
    protected int page = 0;
    protected int size = 0;
    protected Collection<String> sorts = new LinkedList<>();
    protected Collection<SortBuilder> sortBuilders = new LinkedList<>();
    protected Collection<CriteriaBuilder> criteriaBuilders = new LinkedList<>();
    protected Collection<String> queries = new LinkedList<>();
    protected Set<String> dropKeys = new HashSet<>();

    public QueryBuilder() {
    }

    public QueryBuilder criteriaRequests(List<CriteriaBuilder> criteriaBuilders) {
        this.criteriaBuilders = criteriaBuilders;
        return this;
    }

    public QueryBuilder queries(Collection<String> queries) {
        this.queries = queries;
        return this;
    }

    public QueryBuilder queries(String[] queries) {
        this.queries = Arrays.asList(queries);
        return this;
    }

    public QueryBuilder dropKey(String... keys) {
        this.dropKeys = new HashSet<>(Arrays.asList(keys));
        return this;
    }

    public QueryBuilder sortsRequests(List<SortBuilder> sortBuilders) {
        this.sortBuilders = sortBuilders;
        return this;
    }

    public QueryBuilder sorts(Collection<String> sorts) {
        this.sorts = sorts;
        return this;
    }

    public QueryBuilder sorts(String[] sorts) {
        this.sorts = Arrays.asList(sorts);
        return this;
    }

    public QueryBuilder and(CriteriaBuilder criteriaBuilder) {
        this.andCriteriaBuilders.add(criteriaBuilder);
        return this;
    }

    public QueryBuilder and(String query) {
        this.queries.add(query);
        return this;
    }

    public QueryBuilder page(int page) {
        this.page = page;
        return this;
    }

    public QueryBuilder size(int size) {
        this.size = size;
        return this;
    }

    public Criteria criteria() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = new Criteria();
        for (String query : queries) {
            this.criteriaBuilders.add(CriteriaBuilder.resolve(query));
        }
        List<CriteriaBuilder> filtered = criteriaBuilders.stream()
                .filter(x -> !dropKeys.contains(x.key()))
                .collect(Collectors.toList());
        filtered.addAll(this.andCriteriaBuilders);
        List<CriteriaBuilder> reduced = CriteriaBuilder.reduce(filtered);
        for (CriteriaBuilder criteriaBuilder : reduced) {
            criteria = criteriaBuilder.chain(criteria);
        }
        return criteria;
    }

    public Sort sort() throws SortOperationNotSupported, SortPatternNotMatchException {
        Sort sort = Sort.unsorted();
        for (String s : sorts) {
            this.sortBuilders.add(SortBuilder.resolve(s));
        }
        List<SortBuilder> filtered = sortBuilders.stream()
                .filter(x -> !dropKeys.contains(x.key()))
                .collect(Collectors.toList());
        for (SortBuilder sortBuilder : filtered) {
            sort = sortBuilder.and(sort);
        }
        return sort;
    }

    public Pageable pageable() {
        return size == 0 ? Pageable.unpaged() : PageRequest.of(page, size);
    }

    public Query build() throws QueryPatternNotMatchException, CriteriaOperationNotSupported, SortOperationNotSupported, SortPatternNotMatchException {
        Criteria criteria = this.criteria();
        Sort sort = this.sort();
        Pageable pageable = this.pageable();
        return new Query(criteria).with(sort).with(pageable);
    }
}
