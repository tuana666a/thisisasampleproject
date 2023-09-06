package vn.parkngo.cloud.backend.cronjobs;

import com.querydsl.core.types.dsl.BooleanExpression;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingCardType;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.SumParkingStationRevenue;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDailyRevenueRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationMonthlyRevenueRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

@Component
@Slf4j
@Profile("cronjob")
public class CronCreateParkingStationRevenueReport {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingStationDailyRevenueRepository simpleParkingStationDailyRevenueRepository;

    @Autowired
    private SimpleParkingStationMonthlyRevenueRepository simpleParkingStationMonthlyRevenueRepository;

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
                Aggregation.group("parkingStationId", "type").sum("money").as("totalRevenue"),
                Aggregation.project("parkingStationId", "type", "totalRevenue")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.TURN_TICKET)).thenValueOf("totalRevenue").otherwise(0)).as("totalDailyParkingCardRevenue")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.MONTHLY_TICKET)).thenValueOf("totalRevenue").otherwise(0)).as("totalMonthlyParkingCardRevenue"),
                Aggregation.group("parkingStationId").sum("totalRevenue").as("totalRevenue")
                        .max("totalDailyParkingCardRevenue").as("totalDailyParkingCardRevenue")
                        .max("totalMonthlyParkingCardRevenue").as("totalMonthlyParkingCardRevenue"),
                Aggregation.project("totalRevenue", "totalDailyParkingCardRevenue", "totalMonthlyParkingCardRevenue").and("parkingStationId").previousOperation()
        );

        AggregationResults<SumParkingStationRevenue> results = mongoTemplate.aggregate(agg, SumParkingStationRevenue.class);

        results.getMappedResults().forEach(sum -> {
            ObjectId parkingStationObjectId = sum.getParkingStationId();
            simpleParkingStationRepository.findById(parkingStationObjectId).ifPresent(parkingStation -> {
                BooleanExpression query = QParkingStationDailyRevenue.parkingStationDailyRevenue.parkingStationId.eq(parkingStation.getId())
                        .and(QParkingStationDailyRevenue.parkingStationDailyRevenue.reportTimeId.eq(reportTimeId));
                if (simpleParkingStationDailyRevenueRepository.exists(query)) {
                    log.info("existed {} parking-stations {}", reportTimeId, parkingStation.getId());
                    return;
                }
                ParkingStationDailyRevenue report = new ParkingStationDailyRevenue();
                report.setReportTimeId(reportTimeId);
                report.setReportTimeCode(reportTimeCode);
                report.setYear(yesterday.getYear());
                report.setMonth(yesterday.getMonthValue());
                report.setDayOfMonth(yesterday.getDayOfMonth());
                report.setParkingStationId(parkingStationObjectId);
                report.setRevenue(sum.getTotalRevenue());
                report.setDailyParkingCardRevenue(sum.getTotalDailyParkingCardRevenue());
                report.setMonthlyParkingCardRevenue(sum.getTotalMonthlyParkingCardRevenue());
                report.setUnit(parkingStation.getParkingFeeUnit());
                report.setCreatedAt(System.currentTimeMillis());
                simpleParkingStationDailyRevenueRepository.save(report);
                log.info("parking-station {} daily-revenue reportTimeId {} parking-stations {}", parkingStationObjectId, reportTimeId, parkingStation.getId());
            });
        });
    }

    @Scheduled(cron = "0 0 0 1 * *") // every 1st day of month
    public void createMonthlyReport() {
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime lastMonth = today.minusMonths(1);
        long todayMilliseconds = today.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000;
        long lastMonthMilliseconds = lastMonth.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000;

        String reportTimeId = lastMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Long reportTimeCode = Long.parseLong(lastMonth.format(DateTimeFormatter.ofPattern("yyyyMM")));

        TypedAggregation<ParkingHistory> agg = newAggregation(ParkingHistory.class,
                Aggregation.match(Criteria.where("createdAt").gt(lastMonthMilliseconds).lt(todayMilliseconds)),
                Aggregation.group("parkingStationId", "type").sum("money").as("totalRevenue"),
                Aggregation.project("parkingStationId", "type", "totalRevenue")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.TURN_TICKET)).thenValueOf("totalRevenue").otherwise(0)).as("totalDailyParkingCardRevenue")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("type").equalToValue(ParkingCardType.MONTHLY_TICKET)).thenValueOf("totalRevenue").otherwise(0)).as("totalMonthlyParkingCardRevenue"),
                Aggregation.group("parkingStationId").sum("totalRevenue").as("totalRevenue")
                        .max("totalDailyParkingCardRevenue").as("totalDailyParkingCardRevenue")
                        .max("totalMonthlyParkingCardRevenue").as("totalMonthlyParkingCardRevenue"),
                Aggregation.project("totalRevenue", "totalDailyParkingCardRevenue", "totalMonthlyParkingCardRevenue").and("parkingStationId").previousOperation()
        );

        AggregationResults<SumParkingStationRevenue> results = mongoTemplate.aggregate(agg, SumParkingStationRevenue.class);

        results.getMappedResults().forEach(sum -> {
            ObjectId parkingStationObjectId = sum.getParkingStationId();
            simpleParkingStationRepository.findById(parkingStationObjectId).ifPresent(parkingStation -> {
                BooleanExpression matchParkingStation = QParkingStationMonthlyRevenue.parkingStationMonthlyRevenue.parkingStationId.eq(parkingStation.getId());
                BooleanExpression matchReportTimeId = QParkingStationMonthlyRevenue.parkingStationMonthlyRevenue.reportTimeId.eq(reportTimeId);
                if (simpleParkingStationMonthlyRevenueRepository.exists(matchParkingStation.and(matchReportTimeId))) {
                    log.info("existed monthly-revenue reportTimeId {} parking-stations {}", reportTimeId, parkingStation.getId());
                    return;
                }
                ParkingStationMonthlyRevenue report = new ParkingStationMonthlyRevenue();
                report.setReportTimeId(reportTimeId);
                report.setReportTimeCode(reportTimeCode);
                report.setYear(lastMonth.getYear());
                report.setMonth(lastMonth.getMonthValue());
                report.setDayOfMonth(lastMonth.getDayOfMonth());
                report.setParkingStationId(parkingStationObjectId);
                report.setRevenue(sum.getTotalRevenue());
                report.setDailyParkingCardRevenue(sum.getTotalDailyParkingCardRevenue());
                report.setMonthlyParkingCardRevenue(sum.getTotalMonthlyParkingCardRevenue());
                report.setUnit(parkingStation.getParkingFeeUnit());
                report.setCreatedAt(System.currentTimeMillis());
                simpleParkingStationMonthlyRevenueRepository.save(report);
                log.info("parking-station {} monthly-revenue reportTimeId {} parking-stations {}", parkingStationObjectId, reportTimeId, parkingStation.getId());
            });
        });
    }
}
