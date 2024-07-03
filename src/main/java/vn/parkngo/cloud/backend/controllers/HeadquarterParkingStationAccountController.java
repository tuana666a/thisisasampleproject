package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.DeleteResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.ExistedException;
import vn.parkngo.cloud.backend.exceptions.FieldRequiredException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateHeadquarterUserAccountRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationAccountController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/accounts")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateHeadquarterUserAccountRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        if (!mongoTemplate.exists(new Query(Criteria.where(KHeadquarter.id).is(headquarterId)), Headquarter.class)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<HeadquarterUserAccount> accounts = new LinkedList<>();
        List<RoleAssociation> roleAssociations = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String phoneNumber = body.getPhoneNumber();
                if (isNull(phoneNumber)) {
                    throw new FieldRequiredException("body.phoneNumber");
                }
                if (mongoTemplate.exists(new Query(Criteria.where(KHeadquarterUserAccount.phoneNumber).is(phoneNumber)), HeadquarterUserAccount.class)) {
                    throw new ExistedException(NS.builder().headquarterUsers().phoneNumbers(phoneNumber));
                }
                HeadquarterUserAccount account = new HeadquarterUserAccount();
                account.updateRns();
                account.setUsername(body.getUsername());
                account.setPhoneNumber(body.getPhoneNumber());
                account.setPassword(PasswordUtils.hash(body.getPassword()));
                account.setHeadquarterId(headquarterId);
                account.setParkingStationId(parkingStationId);
                account.setPhoneNumber(body.getPhoneNumber());
                account.setName(body.getName());
                account.setEmail(body.getEmail());
                account.setAddress(body.getAddress());
                account.setFullName(body.getFullName());
                accounts.add(account);
                RoleAssociation roleAssociation = new RoleAssociation();
                roleAssociation.setAccountNameSpace(account.getRns());
                roleAssociation.setResourceNameSpace(NS.builder().parkingStations(parkingStationId).build());
                roleAssociation.setAllowActionNames("List,Get,Put,Post"); // TODO: configurable from settings for example
                roleAssociation.setResourceType(NS.PARKING_STATION);
                roleAssociation.setRoleName("Guard");
                roleAssociations.add(roleAssociation);
                return BaseResponse.success(account);
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(accounts);
        mongoTemplate.insertAll(roleAssociations);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/accounts")
    public ResponseEntity<BaseResponse<List<HeadquarterUserAccount>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("List", NS.builder().headquarters(headquarterId));
        if (!mongoTemplate.exists(new Query(Criteria.where(KHeadquarter.id).is(headquarterId)), Headquarter.class)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<HeadquarterUserAccount> accounts = new QueryExecutor<>(mongoTemplate, HeadquarterUserAccount.class)
                .queries(queries)
                .sorts(sorts)
                .page(page)
                .size(size)
                .opts(opts)
                .addDropKey(KHeadquarterUserAccount.headquarterId, KHeadquarterUserAccount.parkingStationId)
                .addCriteriaPart(KHeadquarterUserAccount.headquarterId, Operator.EQ, headquarterId)
                .addCriteriaPart(KHeadquarterUserAccount.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> deleteMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        if (!mongoTemplate.exists(new Query(Criteria.where(KHeadquarter.id).is(headquarterId)), Headquarter.class)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        HeadquarterUserAccount account = mongoTemplate.findOne(new Query(
                Criteria.where(KHeadquarterUserAccount.id).is(accountId)
                        .and(KHeadquarterUserAccount.headquarterId).is(headquarterId)
                        .and(KHeadquarterUserAccount.parkingStationId).is(parkingStationId)
        ), HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).accounts(accountId));
        DeleteResult deleteRoleAssociationResult = mongoTemplate.remove(new Query(Criteria.where(KRoleAssociation.accountNameSpace).is(account.getRns())), RoleAssociation.class);
        // TODO: do something with delete result
        DeleteResult deleteAccountResult = mongoTemplate.remove(account);
        // TODO: do something with delete result
        return ResponseEntity.ok(BaseResponse.success(account));
    }
}
