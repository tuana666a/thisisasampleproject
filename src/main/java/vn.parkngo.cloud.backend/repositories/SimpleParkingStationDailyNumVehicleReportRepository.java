package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationDailyNumVehicleReport;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationDailyNumVehicleReportRepository extends SimpleRepository<ParkingStationDailyNumVehicleReport, ObjectId>, QuerydslPredicateExecutor<ParkingStationDailyNumVehicleReport> {
}
