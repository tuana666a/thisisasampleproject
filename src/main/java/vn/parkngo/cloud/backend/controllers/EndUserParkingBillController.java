package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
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
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.*;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.LinkedList;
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

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId billObjectId = ObjectIdUtils.force(billId);

        if (!simpleEndUserHasParkingBillRepository.existsByEndUserAccountIdAndParkingBillId(billObjectId, accountObjectId)) {
            throw new ParkingBillNotBelongToEndUserException(billId, accountId);
        }
        ParkingBill parkingBill = simpleParkingBillRepository.findById(billObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingBills(billId)));

        if (!Objects.equals(parkingBill.getStatus(), ParkingBillStatus.PAID)) {
            throw new ParkingBillPaidException(billId);
        }

        mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(accountObjectId)),
                new Update().inc(UpdateEndUserAccount.balance, -(parkingBill.getValue())),
                EndUserAccount.class);
        mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(billObjectId)),
                UpdateParkingBill.status(ParkingBillStatus.PAID),
                ParkingBill.class);

        return ResponseEntity.ok(BaseResponse.success(billId));
    }

    @GetMapping("/current/parking-bills")
    public ResponseEntity<BaseResponse<List<ParkingBill>>> findCurrentBills(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        List<ObjectId> billIds = new QueryExecutor<>(EndUserHasParkingBill.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UpdateEndUserHasParkingBill.endUserAccountId)
                        .sorts(sorts)
                        .page(page).size(size)
                        .and(CriteriaBuilder.from(UpdateEndUserHasParkingBill.endUserAccountId, "==", accountObjectId)))
                .find()
                .stream()
                .map(x -> x.getParkingBillId())
                .collect(Collectors.toList());
        List<ParkingBill> bills = new LinkedList<>();
        simpleParkingBillRepository.findAllById(billIds).forEach(x -> bills.add(x));
        return ResponseEntity.ok(BaseResponse.success(bills));
    }
}
