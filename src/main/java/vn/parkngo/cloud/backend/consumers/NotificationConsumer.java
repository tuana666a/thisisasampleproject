package vn.parkngo.cloud.backend.consumers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserNotification;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.UpdateEndUserAccount;
import vn.parkngo.cloud.backend.payloads.ManyMessage;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserNotificationRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Slf4j
@Profile("consumer")
public class NotificationConsumer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired SimpleEndUserNotificationRepository simpleEndUserNotificationRepository;

    @RabbitListener(queuesToDeclare = {@Queue(name = QueueName.SEND_ONE_NOTIFICATION)})
    public void sendOne(Notification notification) {
        try {
            ObjectId headquarterId = notification.getHeadquarterId();
            String targetEndUser = Optional.ofNullable(notification.getTargetEndUser()).orElse("" /*all end user of headquarter*/);
            Opts opts = new Opts();
            opts.addIgnoredKeys(UpdateEndUserAccount.headquarterId);
            Criteria criteria = new QueryResolver(opts).resolveCriteria(targetEndUser).and(UpdateEndUserAccount.headquarterId).is(headquarterId);
            List<EndUserAccount> endUsers = mongoTemplate.find(new Query(criteria), EndUserAccount.class);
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
        } catch (Exception e) {
            log.error("sendOne", e);
        }
    }
}
