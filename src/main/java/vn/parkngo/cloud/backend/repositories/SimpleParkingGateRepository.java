package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingGate;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingGateRepository extends SimpleRepository<ParkingGate, String> {
    List<ParkingGate> findByParkingStationId(String parkingStationId);

    Optional<ParkingGate> findByIdAndParkingStationId(String id, String parkingStationId);
}
