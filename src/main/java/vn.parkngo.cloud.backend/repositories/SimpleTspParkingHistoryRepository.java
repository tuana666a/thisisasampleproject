package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspParkingHistory;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspParkingHistoryRepository extends SimpleRepository<TspParkingHistory, String> {
}
