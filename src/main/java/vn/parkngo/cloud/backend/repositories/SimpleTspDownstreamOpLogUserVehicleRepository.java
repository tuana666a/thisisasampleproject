package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicle;

@Repository
public interface SimpleTspDownstreamOpLogUserVehicleRepository extends SimpleRepository<TspDownstreamOpLogUserVehicle, ObjectId> {
}
