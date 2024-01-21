package vn.parkngo.cloud.backend.consumers;

import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Opts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserNotification;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.UpdateEndUserAccount;
import vn.parkngo.cloud.backend.payloads.ManyMessage;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserNotificationRepository;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.Arrays;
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
            String headquarterId = notification.getHeadquarterId();
            String targetEndUser = Optional.ofNullable(notification.getTargetEndUser()).orElse("" /*all end user of headquarter*/);
            Opts opts = new Opts();
            opts.regexOptions = "i";
            List<EndUserAccount> endUsers = new QueryExecutor<>(mongoTemplate, EndUserAccount.class)
                    .opts(opts)
                    .queries(Arrays.asList(targetEndUser.split(",")))
                    .addDropKey(UpdateEndUserAccount.headquarterId)
                    .addCriteriaPartLater(UpdateEndUserAccount.headquarterId, Config.EQ, headquarterId)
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
        } catch (Exception e) {
            log.error("sendOne", e);
        }
    }
}
