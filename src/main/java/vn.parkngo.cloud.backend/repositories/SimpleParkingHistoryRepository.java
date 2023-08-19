package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingHistory;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingHistoryRepository extends SimpleRepository<ParkingHistory, ObjectId>, QuerydslPredicateExecutor<ParkingHistory> {
}
