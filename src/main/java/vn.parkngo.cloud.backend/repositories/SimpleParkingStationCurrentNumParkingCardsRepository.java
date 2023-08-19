package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumParkingCards;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationCurrentNumParkingCardsRepository extends SimpleRepository<ParkingStationCurrentNumParkingCards, ObjectId> {
}
