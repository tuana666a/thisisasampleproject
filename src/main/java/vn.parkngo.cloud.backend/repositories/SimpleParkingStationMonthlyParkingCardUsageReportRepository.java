package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationMonthlyParkingCardUsageReport;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationMonthlyParkingCardUsageReportRepository extends SimpleRepository<ParkingStationMonthlyParkingCardUsageReport, ObjectId> {
}
