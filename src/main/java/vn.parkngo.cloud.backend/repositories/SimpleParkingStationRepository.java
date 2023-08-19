package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStation;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingStationRepository extends SimpleRepository<ParkingStation, ObjectId>, QuerydslPredicateExecutor<ParkingStation> {
    List<ParkingStation> findByHeadquarterId(ObjectId headquarterId);

    List<ParkingStation> findByHeadquarterIdIsNull();

    Optional<ParkingStation> findByParkingStationCode(String code);

    boolean existsByIdAndHeadquarterId(ObjectId id, ObjectId headquarterId);

    Optional<ParkingStation> findByIdAndHeadquarterId(ObjectId id, ObjectId headquarterId);

    boolean existsByParkingStationCode(String code);
}
