package vn.parkngo.cloud.backend.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationSoftwareAccount;
import vn.parkngo.cloud.backend.models.UParkingStationSoftwareAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateSoftwareAccountRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationSoftwareAccountRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.utils.CCriteria;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationSoftwareAccountController {
    @Autowired
    private SimpleParkingStationSoftwareAccountRepository simpleParkingStationSoftwareAccountRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<ParkingStationSoftwareAccount>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingStationSoftwareAccount> softwareAccounts = new QueryExecutor<>(ParkingStationSoftwareAccount.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UParkingStationSoftwareAccount.parkingStationId)
                        .and(CriteriaBuilder.from(UParkingStationSoftwareAccount.parkingStationId, "==", parkingStationObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @GetMapping("/{parkingStationId}/software-accounts/{accountId}")
    public ResponseEntity<BaseResponse<ParkingStationSoftwareAccount>> getById(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId softwareAccountObjectId = ObjectIdUtils.force(softwareAccountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStationSoftwareAccount softwareAccount = simpleParkingStationSoftwareAccountRepository.findByIdAndParkingStationId(softwareAccountObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId)));

        return ResponseEntity.ok(BaseResponse.success(softwareAccount));
    }

    @PutMapping("/{parkingStationId}/software-accounts/{accountId}/api-key/refresh")
    public ResponseEntity<BaseResponse<String>> refreshApiKey(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId softwareAccountObjectId = ObjectIdUtils.force(softwareAccountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        Query q = new Query(CCriteria.idIs(softwareAccountObjectId).and(UParkingStationSoftwareAccount.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, Update.update(UParkingStationSoftwareAccount.apiKey, UUID.randomUUID().toString()), ParkingStationSoftwareAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId));
        }
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/software-accounts/{accountId}/api-key/authentication")
    public ResponseEntity<BaseResponse<String>> getByApiKeyAuthentication(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("accountId") String softwareAccountId
    ) throws SafeException, JsonProcessingException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId softwareAccountObjectId = ObjectIdUtils.force(softwareAccountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStationSoftwareAccount softwareAccount = simpleParkingStationSoftwareAccountRepository.findByIdAndParkingStationId(softwareAccountObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId)));
        Authentication authentication = new Authentication();
        authentication.setAccountId(softwareAccountId);
        authentication.setNameSpace(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId));
        authentication.setApiKey(softwareAccount.getApiKey());
        return ResponseEntity.ok(BaseResponse.success(Authentication.join(softwareAccountId, softwareAccount.getApiKey())));
    }

    @PostMapping("/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<ParkingStationSoftwareAccount>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateSoftwareAccountRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingStationSoftwareAccount> softwareAccounts = bodies.getData().stream().map(body -> {
            ParkingStationSoftwareAccount account = new ParkingStationSoftwareAccount();
            account.setUsername(body.getUsername());
            account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
            account.setParkingStationId(parkingStation.getId());
            account.setHeadquarterId(parkingStation.getHeadquarterId());
            account.setApiKey(UUID.randomUUID().toString());
            account.setCreatedAt(System.currentTimeMillis());
            account.setUpdatedAt(System.currentTimeMillis());
            return account;
        }).collect(Collectors.toList());

        simpleParkingStationSoftwareAccountRepository.saveAll(softwareAccounts);

        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @DeleteMapping("/{parkingStationId}/software-accounts/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingStationSoftwareAccount> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.force(id);
                ParkingStationSoftwareAccount account = simpleParkingStationSoftwareAccountRepository.findByIdAndParkingStationId(objectId, parkingStationObjectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(id)));
                toBeDeleted.add(account);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingStationSoftwareAccountRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
