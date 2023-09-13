package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/standalone-parking-stations")
@Validated
public class StandaloneParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping()
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        List<ParkingStation> parkingStations = new QueryExecutor<>(ParkingStation.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UParkingStation.headquarterId)
                        .and(CriteriaBuilder.from(UParkingStation.headquarterId, "==", null))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }
}
