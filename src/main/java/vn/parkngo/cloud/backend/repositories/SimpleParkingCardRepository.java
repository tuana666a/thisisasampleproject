package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingCard;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingCardRepository extends SimpleRepository<ParkingCard, ObjectId>, QuerydslPredicateExecutor<ParkingCard> {
    List<ParkingCard> findByParkingStationId(ObjectId parkingStationId);

    Optional<ParkingCard> findByIdAndParkingStationId(ObjectId id, ObjectId parkingStationId);

    Optional<ParkingCard> findByIdAndHeadquarterId(ObjectId id, ObjectId headquarterId);

    Optional<ParkingCard> findByHeadquarterIdAndParkingStationIdAndId(ObjectId headquarterId, ObjectId parkingStationId, ObjectId id);

    List<ParkingCard> findByHeadquarterId(ObjectId headquarterId);

    List<ParkingCard> findByHeadquarterIdAndParkingStationId(ObjectId headquarterId, ObjectId parkingStationId);

    boolean existsByCode(String code);

    List<ParkingCard> findByType(String type);
}
