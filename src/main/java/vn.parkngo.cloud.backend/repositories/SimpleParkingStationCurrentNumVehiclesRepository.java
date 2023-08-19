package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumVehicles;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationCurrentNumVehiclesRepository extends SimpleRepository<ParkingStationCurrentNumVehicles, ObjectId> {
}
