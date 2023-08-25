package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspUserVehicleOpCheckpoint;

@Repository
public interface SimpleTspUserVehicleOpCheckpointRepository extends SimpleRepository<TspUserVehicleOpCheckpoint, ObjectId> {
}
