package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspUserVehicleOpLog;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspUserVehicleOpLogRepository extends SimpleRepository<TspUserVehicleOpLog, ObjectId> {
}
