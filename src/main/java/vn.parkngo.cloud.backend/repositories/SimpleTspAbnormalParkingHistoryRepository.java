package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspAbnormalParkingHistory;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspAbnormalParkingHistoryRepository extends SimpleRepository<TspAbnormalParkingHistory, String> {
}
