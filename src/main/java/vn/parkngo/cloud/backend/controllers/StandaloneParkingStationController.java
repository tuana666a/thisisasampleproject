package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaRequest;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/standalone-parking-stations")
@Validated
public class StandaloneParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping()
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        List<ParkingStation> parkingStations = new QueryExecutor<>(ParkingStation.class)
                .queries(queries)
                .dropKey("headquarterId")
                .and(CriteriaRequest.from("headquarterId", "==", null))
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }
}
