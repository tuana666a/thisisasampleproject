package vn.parkngo.cloud.backend.libs.queryresolver;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.query.Criteria;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.CriteriaOperationNotSupported;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryPatternNotMatchException;

public class CriteriaBuilderTests {
    @Test
    public void testIs() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("name==tuana9a").build();
        Assertions.assertEquals(criteria, Criteria.where("name").is("tuana9a"));
    }

    @Test
    public void testNe() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("name!=tuana9a").build();
        Assertions.assertEquals(criteria, Criteria.where("name").ne("tuana9a"));
    }

    @Test
    public void testGt() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("age>10").build();
        Assertions.assertEquals(criteria, Criteria.where("age").gt(10));
    }

    @Test
    public void testLt() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("age<10").build();
        Assertions.assertEquals(criteria, Criteria.where("age").lt(10));
    }

    @Test
    public void testGte() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("age>=10").build();
        Assertions.assertEquals(criteria, Criteria.where("age").gte(10));
    }

    @Test
    public void testLte() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("age<=10").build();
        Assertions.assertEquals(criteria, Criteria.where("age").lte(10));
    }

    @Test
    public void testIn() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("ids@=1;2;3").build();
        Assertions.assertEquals(criteria, Criteria.where("ids").in(1, 2, 3));
    }

    @Test
    public void testEqNull() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("name==null").build();
        Assertions.assertEquals(criteria, Criteria.where("name").is(null));
    }

    @Test
    public void testEqUndefined() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        Criteria criteria = CriteriaBuilder.resolve("name==undefined").build();
        Assertions.assertEquals(criteria, Criteria.where("name").is(null));
    }

    @Test
    public void testLtGt() throws CriteriaOperationNotSupported, QueryPatternNotMatchException {
        CriteriaBuilder c1 = CriteriaBuilder.resolve("age>5");
        CriteriaBuilder c2 = CriteriaBuilder.resolve("age<10");
        CriteriaBuilder c3 = CriteriaBuilder.resolve("age!=8");
        Criteria criteria = c1.build(c2.build(c3.build()));
        Assertions.assertEquals(criteria, Criteria.where("age").gt(5).lt(10).ne(8));
    }
}
