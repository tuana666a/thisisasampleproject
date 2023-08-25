package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspParkingArea;

@Repository
public interface SimpleTspParkingAreaRepository extends SimpleRepository<TspParkingArea, String> {
}
