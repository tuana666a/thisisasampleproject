package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingAreaCurrentNumVehicles;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingAreaCurrentNumVehiclesRepository extends SimpleRepository<ParkingAreaCurrentNumVehicles, ObjectId>, QuerydslPredicateExecutor<ParkingAreaCurrentNumVehicles> {
}
