package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.QNotification;
import vn.parkngo.cloud.backend.models.UNotification;
import vn.parkngo.cloud.backend.repositories.SimpleNotificationRepository;
import vn.parkngo.cloud.backend.utils.QQuery;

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
        for (Notification notification : simpleNotificationRepository.findAll(QNotification.notification.notifyAt.lt(System.currentTimeMillis())
                .and(QNotification.notification.sent.isFalse()))) {
            mongoTemplate.updateFirst(QQuery.idIs(notification.getId()), Update.update(UNotification.sent, true), Notification.class);
            rabbitTemplate.convertAndSend(QueueName.SEND_ONE_NOTIFICATION, notification);
            log.info("send-notification {}", notification.getId());
        }
    }
}
