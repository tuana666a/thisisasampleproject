package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspUserVehicle;

@Repository
@Deprecated
public interface SimpleTspUserVehicleRepository extends SimpleRepository<TspUserVehicle, String> {
}
