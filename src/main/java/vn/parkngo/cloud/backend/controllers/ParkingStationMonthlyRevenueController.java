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
import vn.parkngo.cloud.backend.models.KParkingStationMonthlyRevenue;
import vn.parkngo.cloud.backend.models.ParkingStationMonthlyRevenue;
import vn.parkngo.cloud.backend.models.UpdateParkingStationMonthlyRevenue;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationMonthlyRevenueRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationMonthlyRevenueController {

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingStationMonthlyRevenueRepository simpleParkingStationMonthlyRevenueRepository;

    @Autowired
    private MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/{parkingStationId}/monthly-revenues")
    public ResponseEntity<BaseResponse<List<ParkingStationMonthlyRevenue>>> find(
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
