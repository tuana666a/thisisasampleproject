package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspParkingHistory;

@Repository
@Deprecated
public interface SimpleTspParkingHistoryRepository extends SimpleRepository<TspParkingHistory, String> {
}
