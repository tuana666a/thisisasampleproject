package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingCardType;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStationDailyParkingCardUsageReport;
import vn.parkngo.cloud.backend.models.ParkingStationMonthlyParkingCardUsageReport;
import vn.parkngo.cloud.backend.payloads.CountParkingCard;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

@Component
@Slf4j
@Profile("cronjob")
public class CronCreateParkingStationParkingCardUsageReport {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Scheduled(cron = "0 0 0 * * *") // every night at 0:00
    public void createDailyReport() {
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime yesterday = today.minusDays(1);

        long todayMilliseconds = today.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000;
        long yesterdayMilliseconds = yesterday.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000;

        String reportTimeId = yesterday.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Long reportTimeCode = Long.parseLong(yesterday.format(DateTimeFormatter.ofPattern("yyyyMMdd")));

        TypedAggregation<ParkingHistory> agg = newAggregation(ParkingHistory.class,
                Aggregation.match(Criteria.where("createdAt").gt(yesterdayMilliseconds).lt(todayMilliseconds)),
                Aggregation.group("parkingStationId", "type").count().as("count"),
                Aggregation.project("parkingStationId", "type", "count")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.TURN_TICKET)).thenValueOf("count").otherwise(0)).as("countDailyParkingCard")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.MONTHLY_TICKET)).thenValueOf("count").otherwise(0)).as("countMonthlyParkingCard"),
                Aggregation.group("parkingStationId").sum("count").as("totalCount")
                        .max("countDailyParkingCard").as("countDailyParkingCard")
                        .max("countMonthlyParkingCard").as("countMonthlyParkingCard"),
                Aggregation.project("totalCount", "countDailyParkingCard", "countMonthlyParkingCard").and("parkingStationId").previousOperation()
        );

        AggregationResults<CountParkingCard> results = mongoTemplate.aggregate(agg, CountParkingCard.class);

        results.getMappedResults().forEach(count -> {
            ParkingStationDailyParkingCardUsageReport report = new ParkingStationDailyParkingCardUsageReport();
            report.setReportTimeId(reportTimeId);
            report.setReportTimeCode(reportTimeCode);
            report.setYear(yesterday.getYear());
            report.setMonth(yesterday.getMonthValue());
            report.setDayOfMonth(yesterday.getDayOfMonth());
            report.setParkingStationId(count.getParkingStationId());
            report.setTotalDailyParkingCardsUsage(count.getCountDailyParkingCard());
            report.setTotalMonthlyParkingCardsUsage(count.getCountMonthlyParkingCard());
            report.setCreatedAt(System.currentTimeMillis());
            mongoTemplate.save(report);
            log.info("new daily-parking-card-usage-report {} parking-stations {} dailyParkingCardUsage {} monthlyParkingCardUsage {}",
                    reportTimeId,
                    count.getParkingStationId(),
                    count.getCountDailyParkingCard(),
                    count.getCountMonthlyParkingCard());
        });
    }

    @Scheduled(cron = "0 0 0 1 * *") // every first date of the month
    public void createMonthlyReport() {
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime lastMonth = today.minusMonths(1);

        long todayMilliseconds = today.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000;
        long lastMonthMilliseconds = lastMonth.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000;

        String reportTimeId = lastMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Long reportTimeCode = Long.parseLong(lastMonth.format(DateTimeFormatter.ofPattern("yyyyMM")));

        TypedAggregation<ParkingHistory> agg = newAggregation(ParkingHistory.class,
                Aggregation.match(Criteria.where("createdAt").gt(lastMonthMilliseconds).lt(todayMilliseconds)),
                Aggregation.group("parkingStationId", "type").count().as("count"),
                Aggregation.project("parkingStationId", "type", "count")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.TURN_TICKET)).thenValueOf("count").otherwise(0)).as("countDailyParkingCard")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.MONTHLY_TICKET)).thenValueOf("count").otherwise(0)).as("countMonthlyParkingCard"),
                Aggregation.group("parkingStationId").sum("count").as("totalCount")
                        .max("countDailyParkingCard").as("countDailyParkingCard")
                        .max("countMonthlyParkingCard").as("countMonthlyParkingCard"),
                Aggregation.project("totalCount", "countDailyParkingCard", "countMonthlyParkingCard").and("parkingStationId").previousOperation()
        );

        AggregationResults<CountParkingCard> results = mongoTemplate.aggregate(agg, CountParkingCard.class);

        results.getMappedResults().forEach(count -> {
            ParkingStationMonthlyParkingCardUsageReport report = new ParkingStationMonthlyParkingCardUsageReport();
            report.setReportTimeId(reportTimeId);
            report.setReportTimeCode(reportTimeCode);
            report.setYear(lastMonth.getYear());
            report.setMonth(lastMonth.getMonthValue());
            report.setDayOfMonth(lastMonth.getDayOfMonth());
            report.setParkingStationId(count.getParkingStationId());
            report.setTotalDailyParkingCardsUsage(count.getCountDailyParkingCard());
            report.setTotalMonthlyParkingCardsUsage(count.getCountMonthlyParkingCard());
            report.setCreatedAt(System.currentTimeMillis());
            mongoTemplate.save(report);
            log.info("new monthly-parking-card-usage-report {} parking-stations {} dailyParkingCardUsage {} monthlyParkingCardUsage {}",
                    reportTimeId,
                    count.getParkingStationId(),
                    count.getCountDailyParkingCard(),
                    count.getCountMonthlyParkingCard());
        });
    }
}
