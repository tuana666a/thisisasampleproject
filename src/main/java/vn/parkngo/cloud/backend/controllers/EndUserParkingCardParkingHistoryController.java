package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.EndUserAccountNotHaveParkingCardException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.UpdateParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.List;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserParkingCardParkingHistoryController {
    @Autowired
    private SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping("/current/parking-cards/{parkingCardId}/parking-histories")
    public ResponseEntity<BaseResponse<List<ParkingHistory>>> find(
            @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        List<ParkingHistory> parkingHistories = new QueryExecutor<>(ParkingHistory.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UpdateParkingHistory.parkingCardId)
                        .and(CriteriaBuilder.from(UpdateParkingHistory.parkingCardId, "==", parkingCardObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }
}
