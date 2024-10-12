package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStation;

import java.util.Optional;

@Repository
public interface SimpleParkingStationRepository extends SimpleRepository<ParkingStation, String> {

    Optional<ParkingStation> findByCode(String code);

    boolean existsByIdAndHeadquarterId(String id, String headquarterId);
}
