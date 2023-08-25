package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingSession;

@Repository
public interface SimpleParkingSessionRepository extends SimpleRepository<ParkingSession, ObjectId> {
}
