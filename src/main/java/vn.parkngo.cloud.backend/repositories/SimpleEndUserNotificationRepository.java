package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.EndUserNotification;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleEndUserNotificationRepository extends SimpleRepository<EndUserNotification, ObjectId>, QuerydslPredicateExecutor<EndUserNotification> {
}
