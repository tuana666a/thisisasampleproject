package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspParkingStationDevice;

@Repository
public interface SimpleTspParkingStationDeviceRepository extends SimpleRepository<TspParkingStationDevice, String> {
}
