package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationNotification;

@Repository
public interface SimpleParkingStationNotificationRepository extends SimpleRepository<ParkingStationNotification, ObjectId> {
}
