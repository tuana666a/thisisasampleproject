package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspUserVehicleOpCheckpoint;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspUserVehicleOpCheckpointRepository extends SimpleRepository<TspUserVehicleOpCheckpoint, ObjectId> {
}
