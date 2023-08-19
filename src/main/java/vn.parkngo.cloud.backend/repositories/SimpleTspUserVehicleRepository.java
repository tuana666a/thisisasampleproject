package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspUserVehicle;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspUserVehicleRepository extends SimpleRepository<TspUserVehicle, String> {
}
