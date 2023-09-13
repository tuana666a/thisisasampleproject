package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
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
import vn.parkngo.cloud.backend.models.ParkingStationDailyRevenue;
import vn.parkngo.cloud.backend.models.UParkingStationDailyRevenue;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationDailyRevenueController {

    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping("/{parkingStationId}/daily-revenues")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyRevenue>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingStationDailyRevenue> reports = new QueryExecutor<>(ParkingStationDailyRevenue.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UParkingStationDailyRevenue.parkingStationId)
                        .and(CriteriaBuilder.from(UParkingStationDailyRevenue.parkingStationId, "==", parkingStationObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();

        return ResponseEntity.ok(BaseResponse.success(reports));
    }
}
