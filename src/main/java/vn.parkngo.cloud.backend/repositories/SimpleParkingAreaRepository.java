package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingArea;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingAreaRepository extends SimpleRepository<ParkingArea, ObjectId> {
    List<ParkingArea> findByParkingStationId(ObjectId parkingStationId);

    Optional<ParkingArea> findByIdAndParkingStationId(ObjectId id, ObjectId parkingStationId);
}
