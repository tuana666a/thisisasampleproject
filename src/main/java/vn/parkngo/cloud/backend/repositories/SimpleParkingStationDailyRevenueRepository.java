package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationDailyRevenue;

@Repository
public interface SimpleParkingStationDailyRevenueRepository extends SimpleRepository<ParkingStationDailyRevenue, ObjectId> {
}
