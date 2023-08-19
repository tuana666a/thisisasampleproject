package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.exceptions.EndUserAccountNotHaveParkingCardException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import com.tuana9a.merij.QueryExecutor;
import com.tuana9a.merij.exceptions.MerijException;
import com.tuana9a.merij.requests.CriteriaRequest;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserParkingCardParkingHistoryController {
    @Autowired
    private SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private AutoMapper autoMapper;

    @GetMapping("/current/parking-cards/{parkingCardId}/parking-histories")
    public ResponseEntity<BaseResponse<List<ParkingHistory>>> find(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, MerijException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.requireObjectId(parkingCardId);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        List<ParkingHistory> parkingHistories = new QueryExecutor<>(ParkingHistory.class)
                .queries(queries)
                .dropKey("parkingCardId")
                .and(CriteriaRequest.from("parkingCardId", "==", parkingCardObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }
}
