package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingAreaCurrentNumVehicles;

@Repository
public interface SimpleParkingAreaCurrentNumVehiclesRepository extends SimpleRepository<ParkingAreaCurrentNumVehicles, ObjectId>, QuerydslPredicateExecutor<ParkingAreaCurrentNumVehicles> {
}
