package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingHistory;

@Repository
public interface SimpleParkingHistoryRepository extends SimpleRepository<ParkingHistory, ObjectId> {
}
