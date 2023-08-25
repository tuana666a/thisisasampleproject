package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserHasParkingBill;

@Repository
public interface SimpleEndUserHasParkingBillRepository extends SimpleRepository<EndUserHasParkingBill, ObjectId>, QuerydslPredicateExecutor<EndUserHasParkingBill> {
    boolean existsByEndUserAccountIdAndParkingBillId(ObjectId endUserAccountId, ObjectId parkingBillId);
}
