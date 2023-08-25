package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumParkingCards;

@Repository
public interface SimpleParkingStationCurrentNumParkingCardsRepository extends SimpleRepository<ParkingStationCurrentNumParkingCards, ObjectId> {
}
