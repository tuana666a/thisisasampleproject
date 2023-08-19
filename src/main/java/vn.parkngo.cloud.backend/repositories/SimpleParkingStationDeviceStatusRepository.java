package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationDeviceStatus;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationDeviceStatusRepository extends SimpleRepository<ParkingStationDeviceStatus, ObjectId> {
}
