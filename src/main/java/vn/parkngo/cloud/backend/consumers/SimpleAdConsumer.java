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
import vn.parkngo.cloud.backend.models.*;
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
            ObjectId headquarterId = simpleAd.getHeadquarterId();
            Opts opts = new Opts();
            opts.addIgnoredKeys(UpdateTspParkingStationDevice.parking_station_id);
            QueryResolver resolver = new QueryResolver(opts);
            Criteria criteria = resolver.resolveCriteria(targetEndUser).and(UpdateEndUserAccount.headquarterId).is(headquarterId);
            Query query = new Query(criteria);
            List<EndUserAccount> endUsers = mongoTemplate.find(query, EndUserAccount.class);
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
        } catch (Exception e) {
            log.error("notifyOne", e);
        }
    }
}
