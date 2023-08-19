package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.EndUserSimpleAd;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleEndUserSimpleAdRepository extends SimpleRepository<EndUserSimpleAd, ObjectId>, QuerydslPredicateExecutor<EndUserSimpleAd> {
}
