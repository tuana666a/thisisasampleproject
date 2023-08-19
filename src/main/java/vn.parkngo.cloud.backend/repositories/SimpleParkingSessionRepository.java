package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingSession;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingSessionRepository extends SimpleRepository<ParkingSession, ObjectId> {
}
