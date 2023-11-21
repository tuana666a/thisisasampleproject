package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStation;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingStationRepository extends SimpleRepository<ParkingStation, String> {
    List<ParkingStation> findByHeadquarterId(String headquarterId);

    Optional<ParkingStation> findByCode(String code);

    boolean existsByIdAndHeadquarterId(String id, String headquarterId);

    Optional<ParkingStation> findByIdAndHeadquarterId(String id, String headquarterId);

    boolean existsByCode(String code);
}
