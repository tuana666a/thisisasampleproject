package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserNotification;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.UpdateNotification;
import vn.parkngo.cloud.backend.payloads.ManyMessage;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserNotificationRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Slf4j
@Profile("consumer")
public class NotificationConsumer {
    @Autowired
    private MongoTemplate mongoTemplate;

    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired SimpleEndUserNotificationRepository simpleEndUserNotificationRepository;

    @RabbitListener(queuesToDeclare = {@Queue(name = QueueName.SEND_ONE_NOTIFICATION)})
    public void sendOne(Notification notification) {
        try {
            String targetEndUser = Optional.ofNullable(notification.getTargetEndUser()).orElse("" /*all end user of headquarter*/);
            List<EndUserAccount> endUsers = new QueryExecutor<>(EndUserAccount.class)
                    .builder(new QueryBuilder().queries(targetEndUser.split(","))
                            .dropKey(UpdateNotification.headquarterId)
                            .and(CriteriaBuilder.from(UpdateNotification.headquarterId, "==", notification.getHeadquarterId())))
                    .find();
            List<EndUserNotification> endUserNotifications = endUsers.stream().map(x -> {
                EndUserNotification endUserNotification = new EndUserNotification();
                endUserNotification.setEndUserAccountId(x.getId());
                endUserNotification.setImage(notification.getImage());
                endUserNotification.setTitle(notification.getTitle());
                endUserNotification.setBody(notification.getBody());
                endUserNotification.setData(notification.getData());
                endUserNotification.setNotifyAt(notification.getNotifyAt());
                endUserNotification.setSourceNotificationId(notification.getId());
                return endUserNotification;
            }).collect(Collectors.toList());
            simpleEndUserNotificationRepository.saveAll(endUserNotifications);
            log.info("sendOne {} end-user-count {}", notification.getId(), endUsers.size());
            ManyMessage<EndUserNotification> message = new ManyMessage<>();
            message.setData(endUserNotifications);
            rabbitTemplate.convertAndSend(QueueName.SEND_MANY_END_USER_PUSH_NOTIFICATION, message);
        } catch (QueryResolverException e) {
            log.error("sendOne", e);
        }
    }
}
