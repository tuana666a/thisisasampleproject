package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.automapper.interfaces.AutoMapper;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStationMonthlyParkingCardUsageReport;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingCardUsageReportRequest;
import vn.parkngo.cloud.backend.payloads.ParkingStationParkingCardUsageReportResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationMonthlyParkingCardUsageReportRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import vn.parkngo.cloud.mongodb.QueryExecutor;
import vn.parkngo.cloud.mongodb.exceptions.QueryException;
import vn.parkngo.cloud.mongodb.requests.CriteriaRequest;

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
    private AutoMapper autoMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    @PostMapping("/{parkingStationId}/monthly-parking-card-usage-report")
    public ResponseEntity<BaseResponse<?>> createReport(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateParkingCardUsageReportRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStationMonthlyParkingCardUsageReport report = new ParkingStationMonthlyParkingCardUsageReport();
        report.setParkingStationId(parkingStationObjectId);
        report.setTotalDailyParkingCardsUsage(body.getTotalDailyParkingCardsUsage());
        report.setTotalMonthlyParkingCardsUsage(body.getTotalMonthlyParkingCardsUsage());
        report.setCreatedAt(System.currentTimeMillis());

        simpleParkingStationMonthlyParkingCardUsageReportRepository.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/monthly-parking-card-usage-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationParkingCardUsageReportResponse>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingStationMonthlyParkingCardUsageReport> usageReports = new QueryExecutor<>(ParkingStationMonthlyParkingCardUsageReport.class)
                .queries(queries)
                .dropKey("parkingStationId")
                .and(CriteriaRequest.from("parkingStationId", "==", parkingStationObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convertList(usageReports, ParkingStationParkingCardUsageReportResponse.class)));
    }
}
