package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspParkingHistory;

@Repository
public interface SimpleTspParkingHistoryRepository extends SimpleRepository<TspParkingHistory, String> {
}
