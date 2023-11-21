package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingBooking;

import java.util.List;

@Repository
public interface SimpleParkingBookingRepository extends SimpleRepository<ParkingBooking, String> {
    List<ParkingBooking> findByEndUserAccountId(String endUserAccountId);

    List<ParkingBooking> findByParkingStationId(String parkingStationId);
}
