package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingBill;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingBillRepository extends SimpleRepository<ParkingBill, ObjectId>, QuerydslPredicateExecutor<ParkingBill> {
}
