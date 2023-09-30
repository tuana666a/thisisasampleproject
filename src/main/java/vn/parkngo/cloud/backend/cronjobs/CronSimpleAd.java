package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserSimpleAdRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
    public void notifyEndUsers() {
        Iterable<SimpleAd> i = simpleSimpleAdRepository.findAll(QSimpleAd.simpleAd.startAt.lt(System.currentTimeMillis())
                .and(QSimpleAd.simpleAd.alreadyNotifiedEndUser.isFalse())
                .and(QSimpleAd.simpleAd.notifyEndUser.isTrue()));
        for (SimpleAd simpleAd : i) {
            simpleAd.setAlreadyNotifiedEndUser(true);
            simpleSimpleAdRepository.save(simpleAd);
            rabbitTemplate.convertAndSend(QueueName.NOTIFY_ONE_SIMPLE_AD, simpleAd);
            log.info("notify-simple-ad {}", simpleAd.getId());
        }
    }

    @Scheduled(cron = "0 * * * * *") // every minute
    public void createEndUserSimpleAd() {
        Iterable<SimpleAd> i = simpleSimpleAdRepository.findAll(QSimpleAd.simpleAd.startAt.lt(System.currentTimeMillis())
                .and(QSimpleAd.simpleAd.endAt.gt(System.currentTimeMillis()))
                .and(QSimpleAd.simpleAd.alreadyBroadcastToEndUser.isFalse()));
        for (SimpleAd simpleAd : i) {
            try {
                String targetEndUser = Optional.ofNullable(simpleAd.getTargetEndUser()).orElse(""); // default all end user of headquarter

                List<EndUserAccount> endUsers = new QueryExecutor<>(EndUserAccount.class)
                        .builder(new QueryBuilder().dropKey(UpdateEndUserAccount.headquarterId)
                                .queries(Arrays.stream(targetEndUser.split(",")).filter(x -> x != null && !x.isEmpty()).collect(Collectors.toList()))
                                .and(CriteriaBuilder.from(UpdateEndUserAccount.headquarterId, "==", simpleAd.getHeadquarterId())))
                        .find();

                List<EndUserSimpleAd> endUserSimpleAds = new LinkedList<>();
                for (EndUserAccount endUser : endUsers) {
                    QEndUserSimpleAd q = QEndUserSimpleAd.endUserSimpleAd;
                    EndUserSimpleAd endUserSimpleAd = simpleEndUserSimpleAdRepository
                            .findOne(q.endUserAccountId.eq(endUser.getId()).and(q.simpleAdId.eq(simpleAd.getId())))
                            .orElse(new EndUserSimpleAd());
                    endUserSimpleAd.setEndUserAccountId(endUser.getId());
                    endUserSimpleAd.setSimpleAdId(simpleAd.getId());
                    endUserSimpleAds.add(endUserSimpleAd);
                }

                simpleEndUserSimpleAdRepository.saveAll(endUserSimpleAds);
                simpleAd.setAlreadyBroadcastToEndUser(true);
                simpleSimpleAdRepository.save(simpleAd);
                log.info("send simple ads {} to {} end users", simpleAd.getId(), endUserSimpleAds.size());
            } catch (QueryResolverException e) {
                log.error("", e);
            }
        }
    }
}
