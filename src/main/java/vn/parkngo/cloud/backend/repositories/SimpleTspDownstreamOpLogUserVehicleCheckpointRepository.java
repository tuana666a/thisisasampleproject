package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicleCheckpoint;

@Repository
public interface SimpleTspDownstreamOpLogUserVehicleCheckpointRepository extends SimpleRepository<TspDownstreamOpLogUserVehicleCheckpoint, ObjectId> {
}
