package vn.parkngo.cloud.backend.cronjobs;

import com.mongodb.bulk.BulkWriteResult;
import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserSimpleAdRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.Q;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
@Profile("cronjob")
public class CronSimpleAd {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleSimpleAdRepository simpleSimpleAdRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private @Autowired SimpleEndUserSimpleAdRepository simpleEndUserSimpleAdRepository;

    @Scheduled(cron = "0 * * * * *") // every minute
    public void notifySimpleAdToEndUser() {
        List<SimpleAd> simpleAds = mongoTemplate.find(new Query(
                Criteria.where(KSimpleAd.startAt).lt(System.currentTimeMillis())
                        .and(KSimpleAd.alreadyNotifiedEndUser).is(false)
                        .and(KSimpleAd.notifyEndUser).is(true)
        ), SimpleAd.class);
        for (SimpleAd simpleAd : simpleAds) {
            simpleAd.setAlreadyNotifiedEndUser(true);
            simpleSimpleAdRepository.save(simpleAd);
            rabbitTemplate.convertAndSend(QueueName.NOTIFY_ONE_SIMPLE_AD, simpleAd);
            log.info("notify-simple-ad {}", simpleAd.getId());
        }
    }

    @Scheduled(cron = "0 * * * * *") // every minute
    public void createEndUserSimpleAd() {
        List<SimpleAd> simpleAds = mongoTemplate.find(new Query(
                Criteria.where(KSimpleAd.startAt).lt(System.currentTimeMillis())
                        .and(KSimpleAd.endAt).gt(System.currentTimeMillis())
                        .and(KSimpleAd.alreadyBroadcastToEndUser).is(false)
        ), SimpleAd.class);
        for (SimpleAd simpleAd : simpleAds) {
            try {
                String simpleAdId = simpleAd.getId();
                String targetEndUser = Optional.ofNullable(simpleAd.getTargetEndUser()).orElse(""); // default all end user of headquarter
                String headquarterId = simpleAd.getHeadquarterId();
                Opts opts = new Opts();
                opts.regexOptions = "i";
                List<EndUserAccount> endUsers = new QueryExecutor<>(mongoTemplate, EndUserAccount.class)
                        .opts(opts)
                        .queries(Arrays.asList(targetEndUser.split(",")))
                        .addDropKey(KParkingCard.headquarterId)
                        .addCriteriaPart(KParkingCard.headquarterId, Operator.EQ, headquarterId)
                        .find();

                BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, EndUserSimpleAd.class);
                for (EndUserAccount endUser : endUsers) {
                    Query q = new Query(Criteria.where(KEndUserSimpleAd.endUserAccountId).is(endUser.getId()).and(KEndUserSimpleAd.simpleAdId).is(simpleAdId));
                    bulkOps.upsert(q, UpdateEndUserSimpleAd.builder().updatedAt(System.currentTimeMillis()).build());
                }
                BulkWriteResult result = bulkOps.execute();
                mongoTemplate.updateFirst(Q.id(simpleAdId), UpdateSimpleAd.builder().alreadyBroadcastToEndUser(true).build(), SimpleAd.class);
                log.info("send simple ads {} to {} end users", simpleAdId, result.getMatchedCount());
            } catch (Exception e) {
                log.error("", e);
            }
        }
    }
}
