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
import vn.parkngo.cloud.backend.models.KParkingStationMonthlyParkingCardUsageReport;
import vn.parkngo.cloud.backend.models.ParkingStationMonthlyParkingCardUsageReport;
import vn.parkngo.cloud.backend.models.UpdateParkingStationMonthlyParkingCardUsageReport;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingCardUsageReportRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationMonthlyParkingCardUsageReportRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationMonthlyParkingCardUsageReportController {

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingStationMonthlyParkingCardUsageReportRepository simpleParkingStationMonthlyParkingCardUsageReportRepository;

    @Autowired
    private MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/{parkingStationId}/monthly-parking-card-usage-report")
    public ResponseEntity<BaseResponse<?>> createReport(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateParkingCardUsageReportRequest body
    ) throws SafeException {
        ParkingStationMonthlyParkingCardUsageReport report = new ParkingStationMonthlyParkingCardUsageReport();
        report.setParkingStationId(parkingStationId);
        report.setTotalDailyParkingCardsUsage(body.getTotalDailyParkingCardsUsage());
        report.setTotalMonthlyParkingCardsUsage(body.getTotalMonthlyParkingCardsUsage());
        report.setCreatedAt(System.currentTimeMillis());

        simpleParkingStationMonthlyParkingCardUsageReportRepository.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/monthly-parking-card-usage-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationMonthlyParkingCardUsageReport>>> find(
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
}
