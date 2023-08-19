package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationDailyParkingCardUsageReport;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationDailyParkingCardUsageReportRepository extends SimpleRepository<ParkingStationDailyParkingCardUsageReport, ObjectId> {
}
