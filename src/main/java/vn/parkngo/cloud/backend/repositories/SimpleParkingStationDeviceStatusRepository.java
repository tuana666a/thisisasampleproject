package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationDeviceStatus;

@Repository
public interface SimpleParkingStationDeviceStatusRepository extends SimpleRepository<ParkingStationDeviceStatus, ObjectId> {
}
