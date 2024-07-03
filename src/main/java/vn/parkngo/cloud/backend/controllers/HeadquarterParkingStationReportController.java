package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateDailyNumVehicleReportRequest;
import vn.parkngo.cloud.backend.payloads.CreateParkingCardUsageReportRequest;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationReportController {
    private @Autowired AuthService authService;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired GridFsTemplate gridFsTemplate;

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-num-vehicle-report")
    public ResponseEntity<BaseResponse<?>> createDailyNumVehicleReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateDailyNumVehicleReportRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationDailyNumVehicleReport report = new ParkingStationDailyNumVehicleReport();
        report.setParkingStationId(parkingStationId);
        report.setDailyNumVehicles(body.getDailyNumVehicles());
        report.setDailyNumPetrolCars(body.getDailyNumPetrolCars());
        report.setDailyNumPetrolMotorbikes(body.getDailyNumPetrolMotorbikes());
        report.setDailyNumElectricCars(body.getDailyNumElectricCars());
        report.setDailyNumElectricMotorbikes(body.getDailyNumElectricMotorbikes());
        report.setCreatedAt(System.currentTimeMillis());
        mongoTemplate.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-num-vehicle-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyNumVehicleReport>>> findDailyNumVehicleReports(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingStationDailyNumVehicleReport> reports = new QueryExecutor<>(mongoTemplate, ParkingStationDailyNumVehicleReport.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationDailyNumVehicleReport.parkingStationId)
                .addCriteriaPart(KParkingStationDailyNumVehicleReport.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-parking-card-usage-report")
    public ResponseEntity<BaseResponse<?>> createDailyCardUserReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateParkingCardUsageReportRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationDailyParkingCardUsageReport report = new ParkingStationDailyParkingCardUsageReport();
        report.setParkingStationId(parkingStationId);
        report.setTotalDailyParkingCardsUsage(body.getTotalDailyParkingCardsUsage());
        report.setTotalMonthlyParkingCardsUsage(body.getTotalMonthlyParkingCardsUsage());
        report.setCreatedAt(System.currentTimeMillis());
        mongoTemplate.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-parking-card-usage-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyParkingCardUsageReport>>> findDailyCardUsageReports(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationDailyParkingCardUsageReport> reports = new QueryExecutor<>(mongoTemplate, ParkingStationDailyParkingCardUsageReport.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationDailyParkingCardUsageReport.parkingStationId)
                .addCriteriaPart(KParkingStationDailyParkingCardUsageReport.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-revenues")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyRevenue>>> findDailyRevenues(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationDailyRevenue> reports = new QueryExecutor<>(mongoTemplate, ParkingStationDailyRevenue.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationDailyRevenue.parkingStationId)
                .addCriteriaPart(KParkingStationDailyRevenue.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-card-usage-report")
    public ResponseEntity<BaseResponse<?>> createMonthlyCardUsageReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateParkingCardUsageReportRequest body
    ) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationMonthlyParkingCardUsageReport report = new ParkingStationMonthlyParkingCardUsageReport();
        report.setParkingStationId(parkingStationId);
        report.setTotalDailyParkingCardsUsage(body.getTotalDailyParkingCardsUsage());
        report.setTotalMonthlyParkingCardsUsage(body.getTotalMonthlyParkingCardsUsage());
        report.setCreatedAt(System.currentTimeMillis());

        mongoTemplate.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-card-usage-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationMonthlyParkingCardUsageReport>>> findMonthlyCardUsageReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationMonthlyParkingCardUsageReport> reports = new QueryExecutor<>(mongoTemplate, ParkingStationMonthlyParkingCardUsageReport.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationMonthlyParkingCardUsageReport.parkingStationId)
                .addCriteriaPart(KParkingStationMonthlyParkingCardUsageReport.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/monthly-revenues")
    public ResponseEntity<BaseResponse<List<ParkingStationMonthlyRevenue>>> findMonthlyRevenues(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingStationMonthlyRevenue> reports = new QueryExecutor<>(mongoTemplate, ParkingStationMonthlyRevenue.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationMonthlyRevenue.parkingStationId)
                .addCriteriaPart(KParkingStationMonthlyRevenue.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }
}
