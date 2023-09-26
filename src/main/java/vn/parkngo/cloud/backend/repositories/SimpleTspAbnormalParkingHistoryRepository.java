package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspAbnormalParkingHistory;

@Deprecated
@Repository
public interface SimpleTspAbnormalParkingHistoryRepository extends SimpleRepository<TspAbnormalParkingHistory, String> {
}
