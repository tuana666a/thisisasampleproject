package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingGate;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingGateRepository extends SimpleRepository<ParkingGate, ObjectId> {
    List<ParkingGate> findByParkingStationId(ObjectId parkingStationId);

    Optional<ParkingGate> findByIdAndParkingStationId(ObjectId id, ObjectId parkingStationId);
}
