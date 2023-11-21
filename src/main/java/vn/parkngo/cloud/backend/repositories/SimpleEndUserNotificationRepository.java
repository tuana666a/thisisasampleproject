package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserNotification;

@Repository
public interface SimpleEndUserNotificationRepository extends SimpleRepository<EndUserNotification, String> {
}
