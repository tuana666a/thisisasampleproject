package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationDailyParkingCardUsageReport;

@Repository
public interface SimpleParkingStationDailyParkingCardUsageReportRepository extends SimpleRepository<ParkingStationDailyParkingCardUsageReport, ObjectId> {
}
