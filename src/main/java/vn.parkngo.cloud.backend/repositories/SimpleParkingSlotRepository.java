package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingSlot;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingSlotRepository extends SimpleRepository<ParkingSlot, ObjectId> {
    List<ParkingSlot> findByParkingStationId(ObjectId parkingStationId);

    Optional<ParkingSlot> findByIdAndParkingStationId(ObjectId id, ObjectId parkingStationId);
}
