package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingArea;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingAreaRepository extends SimpleRepository<ParkingArea, String> {
    List<ParkingArea> findByParkingStationId(String parkingStationId);

    Optional<ParkingArea> findByIdAndParkingStationId(String id, String parkingStationId);
}
