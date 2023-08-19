package vn.parkngo.cloud.backend.cronjobs;

import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.QNotification;
import vn.parkngo.cloud.backend.repositories.SimpleNotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ItsTimeToSendNotificationJob {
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
            notification.setSent(true);
            simpleNotificationRepository.save(notification);
            rabbitTemplate.convertAndSend(QueueName.SEND_ONE_NOTIFICATION, notification);
            log.info("send-notification {}", notification.getId());
        }
    }
}
