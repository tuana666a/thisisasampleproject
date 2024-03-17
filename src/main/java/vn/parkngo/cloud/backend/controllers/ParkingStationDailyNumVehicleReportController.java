package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KParkingStationDailyNumVehicleReport;
import vn.parkngo.cloud.backend.models.ParkingStationDailyNumVehicleReport;
import vn.parkngo.cloud.backend.models.UpdateParkingStationDailyNumVehicleReport;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateDailyNumVehicleReportRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDailyNumVehicleReportRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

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
    private @Autowired AuthService authService;

    @PostMapping("/{parkingStationId}/daily-num-vehicle-report")
    public ResponseEntity<BaseResponse<?>> createOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateDailyNumVehicleReportRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.builder().parkingStations(parkingStationId));
        ParkingStationDailyNumVehicleReport report = new ParkingStationDailyNumVehicleReport();
        report.setParkingStationId(parkingStationId);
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
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().parkingStations(parkingStationId));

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
}
