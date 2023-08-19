package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.EndUserHasParkingCard;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SimpleEndUserHasParkingCardRepository extends SimpleRepository<EndUserHasParkingCard, ObjectId>, QuerydslPredicateExecutor<EndUserHasParkingCard> {
    List<EndUserHasParkingCard> findByEndUserAccountId(ObjectId accountId);

    boolean existsByEndUserAccountIdAndParkingCardId(ObjectId endUserAccountId, ObjectId parkingCardId);
}
