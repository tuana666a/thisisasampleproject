package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspParkingArea;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspParkingAreaRepository extends SimpleRepository<TspParkingArea, String> {
}
