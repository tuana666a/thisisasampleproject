package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStation;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingStationRepository extends SimpleRepository<ParkingStation, ObjectId>, QuerydslPredicateExecutor<ParkingStation> {
    List<ParkingStation> findByHeadquarterId(ObjectId headquarterId);

    Optional<ParkingStation> findByCode(String code);

    boolean existsByIdAndHeadquarterId(ObjectId id, ObjectId headquarterId);

    Optional<ParkingStation> findByIdAndHeadquarterId(ObjectId id, ObjectId headquarterId);

    boolean existsByCode(String code);
}
