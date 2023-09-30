package vn.parkngo.cloud.backend.controllers;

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
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UpdateParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.List;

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
                        .dropKey(UpdateParkingStation.headquarterId)
                        .and(CriteriaBuilder.from(UpdateParkingStation.headquarterId, "==", null))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }
}
