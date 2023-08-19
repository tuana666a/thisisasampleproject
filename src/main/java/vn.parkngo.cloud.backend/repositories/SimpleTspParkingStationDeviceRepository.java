package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspParkingStationDevice;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspParkingStationDeviceRepository extends SimpleRepository<TspParkingStationDevice, String> {
}
