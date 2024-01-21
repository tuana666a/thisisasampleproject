package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingBillStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.ParkingBillNotBelongToEndUserException;
import vn.parkngo.cloud.backend.exceptions.ParkingBillPaidException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.*;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.Q;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserParkingBillController {
    @Autowired
    private SimpleParkingBookingRepository simpleParkingBookingRepository;

    @Autowired
    private SimpleParkingSlotRepository simpleParkingSlotRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleParkingBillRepository simpleParkingBillRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleEndUserHasParkingBillRepository simpleEndUserHasParkingBillRepository;

    @PostMapping("/current/pay-parking-bills/{billId}")
    // TODO: async processing, payment gateway
    public ResponseEntity<BaseResponse<String>> payBill(
            @PathVariable("billId") String billId
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();

        if (!simpleEndUserHasParkingBillRepository.existsByEndUserAccountIdAndParkingBillId(billId, accountId)) {
            throw new ParkingBillNotBelongToEndUserException(billId, accountId);
        }
        ParkingBill parkingBill = simpleParkingBillRepository.findById(billId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingBills(billId)));

        if (!Objects.equals(parkingBill.getStatus(), ParkingBillStatus.PAID)) {
            throw new ParkingBillPaidException(billId);
        }

        mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(accountId)),
                new Update().inc(UpdateEndUserAccount.balance, -(parkingBill.getValue())),
                EndUserAccount.class);
        mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(billId)),
                UpdateParkingBill.status(ParkingBillStatus.PAID),
                ParkingBill.class);

        return ResponseEntity.ok(BaseResponse.success(billId));
    }

    @GetMapping("/current/parking-bills")
    public ResponseEntity<BaseResponse<List<ParkingBill>>> findCurrentBills(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<Object> billIds = new QueryExecutor<>(mongoTemplate, EndUserHasParkingBill.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addCriteriaPartLater(UpdateEndUserHasParkingBill.endUserAccountId, Config.EQ, accountId)
                .addDropKey(UpdateEndUserHasParkingBill.endUserAccountId)
                .find()
                .stream()
                .map(EndUserHasParkingBill::getParkingBillId)
                .collect(Collectors.toList());
        List<ParkingBill> bills = mongoTemplate.find(Q.id.in(billIds), ParkingBill.class);
        return ResponseEntity.ok(BaseResponse.success(bills));
    }
}
