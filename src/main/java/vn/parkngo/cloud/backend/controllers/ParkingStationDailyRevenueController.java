package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStationDailyRevenue;
import vn.parkngo.cloud.backend.models.UpdateParkingStationDailyRevenue;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationDailyRevenueController {

    @Autowired
    private MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/{parkingStationId}/daily-revenues")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyRevenue>>> find(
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


        List<ParkingStationDailyRevenue> reports = new QueryExecutor<>(mongoTemplate, ParkingStationDailyRevenue.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(UpdateParkingStationDailyRevenue.parkingStationId)
                .addCriteriaPart(UpdateParkingStationDailyRevenue.parkingStationId, Config.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }
}
