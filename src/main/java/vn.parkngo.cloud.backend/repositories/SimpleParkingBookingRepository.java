package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingBooking;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SimpleParkingBookingRepository extends SimpleRepository<ParkingBooking, ObjectId> {
    List<ParkingBooking> findByEndUserAccountId(ObjectId endUserAccountId);

    List<ParkingBooking> findByParkingStationId(ObjectId parkingStationId);
}
