package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingCard;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingCardRepository extends SimpleRepository<ParkingCard, String> {
    List<ParkingCard> findByParkingStationId(String parkingStationId);

    Optional<ParkingCard> findByIdAndParkingStationId(String id, String parkingStationId);

    Optional<ParkingCard> findByIdAndHeadquarterId(String id, String headquarterId);

    Optional<ParkingCard> findByHeadquarterIdAndParkingStationIdAndId(String headquarterId, String parkingStationId, String id);

    List<ParkingCard> findByHeadquarterId(String headquarterId);

    List<ParkingCard> findByHeadquarterIdAndParkingStationId(String headquarterId, String parkingStationId);

    boolean existsByCode(String code);

    List<ParkingCard> findByType(String type);
}
