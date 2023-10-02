package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.EndUserAccountNotHaveParkingCardException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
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
    private @Autowired SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/current/parking-cards/{parkingCardId}/parking-histories")
    public ResponseEntity<BaseResponse<List<ParkingHistory>>> find(
            @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateParkingHistory.parkingCardId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateParkingHistory.parkingCardId).is(parkingCardObjectId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<ParkingHistory> parkingHistories = mongoTemplate.find(query, ParkingHistory.class);

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }
}
