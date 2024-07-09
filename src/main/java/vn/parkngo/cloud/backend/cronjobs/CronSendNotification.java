package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.KNotification;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.UpdateNotification;
import vn.parkngo.cloud.backend.repositories.SimpleNotificationRepository;

import java.util.List;

@Component
@Slf4j
@Profile("cronjob")
public class CronSendNotification {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleNotificationRepository simpleNotificationRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Scheduled(cron = "0 * * * * *") // every minute
    public void notifyEndUsers() {
        List<Notification> notifications = mongoTemplate.find(new Query(Criteria.where(KNotification.notifyAt).lt(System.currentTimeMillis())
                        .and(KNotification.sent).is(false)),
                Notification.class);
        for (Notification notification : notifications) {
            String notificationId = notification.getId();
            mongoTemplate.updateFirst(new Query(Criteria.where(KNotification.id).is(notificationId)),
                    UpdateNotification.builder().sent(true).build(),
                    Notification.class);
            rabbitTemplate.convertAndSend(QueueName.SEND_ONE_NOTIFICATION, notification);
            log.info("send-notification {}", notificationId);
        }
    }
}
