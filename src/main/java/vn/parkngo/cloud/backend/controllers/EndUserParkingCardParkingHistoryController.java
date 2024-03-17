package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.EndUserAccountNotHaveParkingCardException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.UpdateParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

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
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingHistory> parkingHistories = new QueryExecutor<>(mongoTemplate, ParkingHistory.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingHistory.parkingCardId)
                .addCriteriaPart(KParkingHistory.parkingCardId, Operator.EQ, parkingCardId)
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }
}
