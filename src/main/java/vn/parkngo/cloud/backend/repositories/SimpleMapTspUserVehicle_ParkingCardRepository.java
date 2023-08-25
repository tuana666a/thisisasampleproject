package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.MapTspUserVehicle_ParkingCard;

@Repository
@Deprecated
public interface SimpleMapTspUserVehicle_ParkingCardRepository extends SimpleRepository<MapTspUserVehicle_ParkingCard, ObjectId> {
}
