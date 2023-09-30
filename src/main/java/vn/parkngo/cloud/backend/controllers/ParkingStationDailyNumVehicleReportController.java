package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingStationDailyNumVehicleReport;
import vn.parkngo.cloud.backend.models.UpdateParkingStationDailyNumVehicleReport;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateDailyNumVehicleReportRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDailyNumVehicleReportRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationDailyNumVehicleReportController {

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingStationDailyNumVehicleReportRepository simpleParkingStationDailyNumVehicleReportRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @PostMapping("/{parkingStationId}/daily-num-vehicle-report")
    public ResponseEntity<BaseResponse<?>> createOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateDailyNumVehicleReportRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStationDailyNumVehicleReport report = new ParkingStationDailyNumVehicleReport();
        report.setParkingStationId(parkingStationObjectId);
        report.setDailyNumVehicles(body.getDailyNumVehicles());
        report.setDailyNumPetrolCars(body.getDailyNumPetrolCars());
        report.setDailyNumPetrolMotorbikes(body.getDailyNumPetrolMotorbikes());
        report.setDailyNumElectricCars(body.getDailyNumElectricCars());
        report.setDailyNumElectricMotorbikes(body.getDailyNumElectricMotorbikes());
        report.setCreatedAt(System.currentTimeMillis());

        simpleParkingStationDailyNumVehicleReportRepository.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/daily-num-vehicle-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyNumVehicleReport>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingStationDailyNumVehicleReport> reports = new QueryExecutor<>(ParkingStationDailyNumVehicleReport.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UpdateParkingStationDailyNumVehicleReport.parkingStationId)
                        .and(CriteriaBuilder.from(UpdateParkingStationDailyNumVehicleReport.parkingStationId, "==", parkingStationObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();

        return ResponseEntity.ok(BaseResponse.success(reports));
    }
}
