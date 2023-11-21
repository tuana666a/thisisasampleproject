package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationMonthlyRevenue;

@Repository
public interface SimpleParkingStationMonthlyRevenueRepository extends SimpleRepository<ParkingStationMonthlyRevenue, ObjectId> {
}
