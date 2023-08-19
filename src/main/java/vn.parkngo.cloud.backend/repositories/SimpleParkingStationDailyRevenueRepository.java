package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationDailyRevenue;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationDailyRevenueRepository extends SimpleRepository<ParkingStationDailyRevenue, ObjectId>, QuerydslPredicateExecutor<ParkingStationDailyRevenue> {
}
