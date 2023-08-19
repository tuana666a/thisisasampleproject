package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationMonthlyRevenue;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationMonthlyRevenueRepository extends SimpleRepository<ParkingStationMonthlyRevenue, ObjectId>, QuerydslPredicateExecutor<ParkingStationMonthlyRevenue> {
}
