package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.SoftwareAccount;
import vn.parkngo.cloud.backend.models.UpdateSoftwareAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateSoftwareAccountRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSoftwareAccountRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationSoftwareAccountController {
    @Autowired
    private SimpleSoftwareAccountRepository simpleSoftwareAccountRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/software-accounts/current")
    public ResponseEntity<BaseResponse<SoftwareAccount>> getCurrent() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        String softwareAccountId = accountId;
        SoftwareAccount softwareAccount = simpleSoftwareAccountRepository.findById(softwareAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().softwareAccounts(accountId)));
        return ResponseEntity.ok(BaseResponse.success(softwareAccount));
    }

    @GetMapping("/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {

        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateSoftwareAccount.parkingStationId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateSoftwareAccount.parkingStationId).is(parkingStationId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<SoftwareAccount> softwareAccounts = mongoTemplate.find(query, SoftwareAccount.class);
        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @GetMapping("/{parkingStationId}/software-accounts/{accountId}")
    public ResponseEntity<BaseResponse<SoftwareAccount>> getById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        SoftwareAccount softwareAccount = simpleSoftwareAccountRepository.findByIdAndParkingStationId(softwareAccountId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId)));

        return ResponseEntity.ok(BaseResponse.success(softwareAccount));
    }

    @PutMapping("/{parkingStationId}/software-accounts/{accountId}/api-key/refresh")
    public ResponseEntity<BaseResponse<String>> refreshApiKey(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        Query q = new Query(C.id(softwareAccountId).and(UpdateSoftwareAccount.parkingStationId).is(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateSoftwareAccount.apiKey(UUID.randomUUID().toString()), SoftwareAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId));
        }
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/software-accounts/{accountId}/api-key/authentication")
    public ResponseEntity<BaseResponse<String>> getByApiKeyAuthentication(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException, JsonProcessingException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        SoftwareAccount softwareAccount = simpleSoftwareAccountRepository.findByIdAndParkingStationId(softwareAccountId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId)));
        Authentication authentication = new Authentication();
        authentication.setAccountId(softwareAccountId);
        authentication.setNameSpace(NS.create().parkingStations(parkingStationId).softwareAccounts(softwareAccountId));
        authentication.setApiKey(softwareAccount.getApiKey());
        return ResponseEntity.ok(BaseResponse.success(Authentication.join(softwareAccountId, softwareAccount.getApiKey())));
    }

    @PostMapping("/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateSoftwareAccountRequest> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<SoftwareAccount> softwareAccounts = bodies.getData().stream().map(body -> {
            SoftwareAccount account = new SoftwareAccount();
            account.setUsername(body.getUsername());
            account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
            account.setParkingStationId(parkingStation.getId());
            account.setHeadquarterId(parkingStation.getHeadquarterId());
            account.setApiKey(UUID.randomUUID().toString());
            account.setCreatedAt(System.currentTimeMillis());
            account.setUpdatedAt(System.currentTimeMillis());
            return account;
        }).collect(Collectors.toList());

        simpleSoftwareAccountRepository.saveAll(softwareAccounts);

        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @DeleteMapping("/{parkingStationId}/software-accounts/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        List<SoftwareAccount> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                SoftwareAccount account = simpleSoftwareAccountRepository.findByIdAndParkingStationId(id, parkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).softwareAccounts(id)));
                toBeDeleted.add(account);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleSoftwareAccountRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
