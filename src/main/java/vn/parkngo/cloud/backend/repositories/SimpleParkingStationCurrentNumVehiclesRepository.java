package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumVehicles;

@Repository
public interface SimpleParkingStationCurrentNumVehiclesRepository extends SimpleRepository<ParkingStationCurrentNumVehicles, String> {
}
