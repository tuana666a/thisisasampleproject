package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.SimpleAd;

@Repository
public interface SimpleSimpleAdRepository extends SimpleRepository<SimpleAd, ObjectId>, QuerydslPredicateExecutor<SimpleAd> {
}
