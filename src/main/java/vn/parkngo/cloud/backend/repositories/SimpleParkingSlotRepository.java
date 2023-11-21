package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingSlot;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingSlotRepository extends SimpleRepository<ParkingSlot, String> {
    List<ParkingSlot> findByParkingStationId(String parkingStationId);

    Optional<ParkingSlot> findByIdAndParkingStationId(String id, String parkingStationId);
}
