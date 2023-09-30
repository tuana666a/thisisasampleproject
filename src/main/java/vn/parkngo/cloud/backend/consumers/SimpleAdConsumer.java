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
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.models.UpdateEndUserAccount;
import vn.parkngo.cloud.backend.payloads.ManyMessage;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserNotificationRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Slf4j
@Profile("consumer")
public class SimpleAdConsumer {
    @Autowired
    private MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired SimpleEndUserNotificationRepository simpleEndUserNotificationRepository;

    @RabbitListener(queuesToDeclare = {@Queue(name = QueueName.NOTIFY_ONE_SIMPLE_AD)})
    public void notifyOne(SimpleAd simpleAd) {
        try {
            String targetEndUser = Optional.ofNullable(simpleAd.getTargetEndUser()).orElse("" /*all end user of headquarter*/);
            List<EndUserAccount> endUsers = new QueryExecutor<>(EndUserAccount.class)
                    .builder(new QueryBuilder().queries(targetEndUser.split(","))
                            .dropKey(UpdateEndUserAccount.headquarterId)
                            .and(CriteriaBuilder.from(UpdateEndUserAccount.headquarterId, "==", simpleAd.getHeadquarterId())))
                    .find();
            List<EndUserNotification> endUserNotifications = endUsers.stream().map(x -> {
                EndUserNotification endUserNotification = new EndUserNotification();
                endUserNotification.setEndUserAccountId(x.getId());
                // TODO set image, icon, ...
                endUserNotification.setTitle(simpleAd.getTitle());
                endUserNotification.setBody(simpleAd.getContent());
                endUserNotification.setNotifyAt(simpleAd.getStartAt());
                endUserNotification.setSourceSimpleAdId(simpleAd.getId());
                return endUserNotification;
            }).collect(Collectors.toList());
            simpleEndUserNotificationRepository.saveAll(endUserNotifications);
            log.info("notifyOne save simpleAd {} endUserNotificationCount {}", simpleAd.getId(), endUsers.size());
            ManyMessage<EndUserNotification> manyMessage = new ManyMessage<>();
            manyMessage.setData(endUserNotifications);
            rabbitTemplate.convertAndSend(QueueName.SEND_MANY_END_USER_PUSH_NOTIFICATION, manyMessage);
        } catch (QueryResolverException e) {
            log.error("notifyOne", e);
        }
    }
}
