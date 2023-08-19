package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationNotification;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleParkingStationNotificationRepository extends SimpleRepository<ParkingStationNotification, ObjectId> {
}
