package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.SimpleAd;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleSimpleAdRepository extends SimpleRepository<SimpleAd, ObjectId>, QuerydslPredicateExecutor<SimpleAd> {
}
