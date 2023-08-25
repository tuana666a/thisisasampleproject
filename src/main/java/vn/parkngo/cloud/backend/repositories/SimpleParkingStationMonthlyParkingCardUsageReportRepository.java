package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationMonthlyParkingCardUsageReport;

@Repository
public interface SimpleParkingStationMonthlyParkingCardUsageReportRepository extends SimpleRepository<ParkingStationMonthlyParkingCardUsageReport, ObjectId> {
}
