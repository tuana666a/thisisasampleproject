package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspUserVehicleOpLog;

@Repository
public interface SimpleTspUserVehicleOpLogRepository extends SimpleRepository<TspUserVehicleOpLog, ObjectId> {
}
