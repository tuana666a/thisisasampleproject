package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStation;

@Repository
public interface SimpleParkingStationRepository extends SimpleRepository<ParkingStation, String> {
    boolean existsByIdAndHeadquarterId(String id, String headquarterId);
}
