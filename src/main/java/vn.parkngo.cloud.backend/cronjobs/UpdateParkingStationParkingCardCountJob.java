package vn.parkngo.cloud.backend.cronjobs;

import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardType;
import vn.parkngo.cloud.backend.payloads.CountParkingCard;
import vn.parkngo.cloud.backend.payloads.CountParkingCardActivateStatus;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumParkingCards;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UpdateParkingStationParkingCardCountJob {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired SimpleParkingStationCurrentNumParkingCardsRepository simpleParkingStationCurrentNumParkingCardsRepository;

    @Scheduled(cron = "0 0 0 * * *") // every night at 0:00
    public void countTotalAndDailyAndMonthly() {
        TypedAggregation<ParkingCard> agg = Aggregation.newAggregation(ParkingCard.class,
                Aggregation.group("parkingStationId", "type").count().as("count"),
                Aggregation.project("parkingStationId", "type", "count")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.TURN_TICKET)).thenValueOf("count").otherwise(0)).as("countDailyParkingCard")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.MONTHLY_TICKET)).thenValueOf("count").otherwise(0)).as("countMonthlyParkingCard"),
                Aggregation.group("parkingStationId")
                        .sum("count").as("totalCount")
                        .max("countDailyParkingCard").as("countDailyParkingCard")
                        .max("countMonthlyParkingCard").as("countMonthlyParkingCard"),
                Aggregation.project("totalCount", "countDailyParkingCard", "countMonthlyParkingCard").and("parkingStationId").previousOperation()
        );

        AggregationResults<CountParkingCard> results = mongoTemplate.aggregate(agg, CountParkingCard.class);

        results.getMappedResults().forEach(count -> {
            ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(count.getParkingStationId())
                    .orElse(new ParkingStationCurrentNumParkingCards(count.getParkingStationId()));
            currentNumParkingCards.setCurrentNumMonthlyParkingCards(count.getCountMonthlyParkingCard());
            currentNumParkingCards.setCurrentNumDailyParkingCards(count.getCountDailyParkingCard());
            simpleParkingStationCurrentNumParkingCardsRepository.save(currentNumParkingCards);
            log.info("parking-station {} current-num-parking-card daily {} monthly {}", currentNumParkingCards.getId(), count.getCountDailyParkingCard(), count.getCountMonthlyParkingCard());
        });
    }

    @Scheduled(cron = "0 0 0 * * *") // every night at 0:00
    public void countActivated() {
        TypedAggregation<ParkingCard> agg = Aggregation.newAggregation(ParkingCard.class,
                Aggregation.group("parkingStationId", "type", "activateStatus").count().as("count"),
                Aggregation.project("parkingStationId", "type", "activateStatus", "count")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("activateStatus").equalToValue(ParkingCardActivateStatus.WAIT_FOR_ACTIVATE)).thenValueOf("count").otherwise(0)).as("countWaitForActivate")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("activateStatus").equalToValue(ParkingCardActivateStatus.ACTIVATED)).thenValueOf("count").otherwise(0)).as("countActivated"),
//                Aggregation.project("parkingStationId", "activateStatus", "type", "countWaitForActivate", "countActivated", "count")
                Aggregation.project("parkingStationId", "type", "activateStatus", "countWaitForActivate", "countActivated", "count")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.DAILY_TICKET)).thenValueOf("countWaitForActivate").otherwise(0)).as("countWaitForActivateDailyParkingCard")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.DAILY_TICKET)).thenValueOf("countActivated").otherwise(0)).as("countActivatedDailyParkingCard")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.MONTHLY_TICKET)).thenValueOf("countWaitForActivate").otherwise(0)).as("countWaitForActivateMonthlyParkingCard")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.MONTHLY_TICKET)).thenValueOf("countActivated").otherwise(0)).as("countActivatedMonthlyParkingCard"),
//                Aggregation.project("parkingStationId", "activateStatus", "type", "countWaitForActivate", "countActivated", "countActivatedDailyParkingCard", "countWaitForActivateDailyParkingCard", "countActivatedMonthlyParkingCard", "countWaitForActivateMonthlyParkingCard", "count")
                Aggregation.group("parkingStationId", "activateStatus")
                        .sum("countActivated").as("countActivated")
                        .sum("countWaitForActivate").as("countWaitForActivate")
                        .max("countWaitForActivateDailyParkingCard").as("countWaitForActivateDailyParkingCard")
                        .max("countWaitForActivateMonthlyParkingCard").as("countWaitForActivateMonthlyParkingCard")
                        .max("countActivatedDailyParkingCard").as("countActivatedDailyParkingCard")
                        .max("countActivatedMonthlyParkingCard").as("countActivatedMonthlyParkingCard"),
//                Aggregation.project("parkingStationId", "activateStatus", "countWaitForActivate", "countActivated", "countActivatedDailyParkingCard", "countWaitForActivateDailyParkingCard", "countActivatedMonthlyParkingCard", "countWaitForActivateMonthlyParkingCard")
                Aggregation.group("parkingStationId")
                        .max("countActivated").as("countActivated")
                        .max("countWaitForActivate").as("countWaitForActivate")
                        .max("countWaitForActivateDailyParkingCard").as("countWaitForActivateDailyParkingCard")
                        .max("countWaitForActivateMonthlyParkingCard").as("countWaitForActivateMonthlyParkingCard")
                        .max("countActivatedDailyParkingCard").as("countActivatedDailyParkingCard")
                        .max("countActivatedMonthlyParkingCard").as("countActivatedMonthlyParkingCard"),
                Aggregation.project("countWaitForActivate", "countActivated", "countActivatedDailyParkingCard", "countWaitForActivateDailyParkingCard", "countActivatedMonthlyParkingCard", "countWaitForActivateMonthlyParkingCard").and("parkingStationId").previousOperation()
        );

        AggregationResults<CountParkingCardActivateStatus> results = mongoTemplate.aggregate(agg, CountParkingCardActivateStatus.class);

        results.getMappedResults().forEach(count -> {
            ObjectId parkingStationId = count.getParkingStationId();
            ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(count.getParkingStationId())
                    .orElse(new ParkingStationCurrentNumParkingCards(count.getParkingStationId()));
            currentNumParkingCards.setCurrentNumActivatedParkingCards(count.getCountActivated());
            currentNumParkingCards.setCurrentNumActivatedDailyParkingCards(count.getCountActivatedDailyParkingCard());
            currentNumParkingCards.setCurrentNumActivatedMonthlyParkingCards(count.getCountActivatedMonthlyParkingCard());
            simpleParkingStationCurrentNumParkingCardsRepository.save(currentNumParkingCards);
            log.info("parking-station {} current-num-activated-parking-card daily {} monthly {}", parkingStationId, count.getCountActivatedDailyParkingCard(), count.getCountActivatedMonthlyParkingCard());
        });
    }
}