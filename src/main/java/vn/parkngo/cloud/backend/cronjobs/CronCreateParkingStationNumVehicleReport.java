package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingVehicleType;
import vn.parkngo.cloud.backend.models.KParkingStationDailyNumVehicleReport;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStationDailyNumVehicleReport;
import vn.parkngo.cloud.backend.payloads.CountNumVehicle;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDailyNumVehicleReportRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static java.util.Objects.isNull;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

@Component
@Slf4j
@Profile("cronjob")
public class CronCreateParkingStationNumVehicleReport {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleParkingStationDailyNumVehicleReportRepository simpleParkingStationDailyNumVehicleReportRepository;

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
                Aggregation.group("parkingStationId", "parkingVehicleType").count().as("count"),
                Aggregation.project("parkingStationId", "parkingVehicleType", "count")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("parkingVehicleType").equalToValue(ParkingVehicleType.PETROL_CAR)).thenValueOf("count").otherwise(0)).as("countPetrolCar")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("parkingVehicleType").equalToValue(ParkingVehicleType.PETROL_MOTORBIKE)).thenValueOf("count").otherwise(0)).as("countPetrolMotorbike")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("parkingVehicleType").equalToValue(ParkingVehicleType.ELECTRIC_CAR)).thenValueOf("count").otherwise(0)).as("countElectricCar")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("parkingVehicleType").equalToValue(ParkingVehicleType.ELECTRIC_MOTORBIKE)).thenValueOf("count").otherwise(0)).as("countElectricMotorbike")
                        .and(ConditionalOperators.when(ComparisonOperators.valueOf("parkingVehicleType").equalToValue(ParkingVehicleType.ELECTRIC_BIKE)).thenValueOf("count").otherwise(0)).as("countElectricBike"),
                Aggregation.group("parkingStationId").sum("count").as("totalCount")
                        .max("countPetrolCar").as("countPetrolCar")
                        .max("countPetrolMotorbike").as("countPetrolMotorbike")
                        .max("countElectricCar").as("countElectricCar")
                        .max("countElectricMotorbike").as("countElectricMotorbike")
                        .max("countElectricBike").as("countElectricBike"),
                Aggregation.project("totalCount", "countPetrolCar", "countPetrolMotorbike", "countElectricCar", "countElectricMotorbike", "countElectricBike").and("parkingStationId").previousOperation()
        );

        AggregationResults<CountNumVehicle> results = mongoTemplate.aggregate(agg, CountNumVehicle.class);

        results.getMappedResults().forEach(count -> {
            String parkingStationId = count.getParkingStationId();

            ParkingStationDailyNumVehicleReport report = mongoTemplate.findOne(new Query(
                    Criteria.where(KParkingStationDailyNumVehicleReport.parkingStationId).is(parkingStationId)
                            .and(KParkingStationDailyNumVehicleReport.reportTimeId).is(reportTimeId)
            ), ParkingStationDailyNumVehicleReport.class);
            if (isNull(report)) report = new ParkingStationDailyNumVehicleReport();
            report.setReportTimeId(reportTimeId);
            report.setReportTimeCode(reportTimeCode);
            report.setParkingStationId(parkingStationId);
            report.setYear(yesterday.getYear());
            report.setMonth(yesterday.getMonthValue());
            report.setDayOfMonth(yesterday.getDayOfMonth());
            report.setDailyNumVehicles(count.getTotalCount());
            report.setDailyNumElectricCars(count.getCountElectricCar());
            report.setDailyNumPetrolCars(count.getCountPetrolCar());
            report.setDailyNumElectricMotorbikes(count.getCountElectricMotorbike());
            report.setDailyNumPetrolMotorbikes(count.getCountPetrolMotorbike());
            report.setCreatedAt(System.currentTimeMillis());
            mongoTemplate.save(report);
            log.info("saved reportTimeId {} parking-stations {} dailyNumVehicles {}", reportTimeId, parkingStationId, count.getTotalCount());
        });
    }
}