package vn.parkngo.cloud.backend.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mongodb.client.result.UpdateResult;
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
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateSoftwareAccountRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSoftwareAccountRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.PasswordUtils;
import vn.parkngo.cloud.backend.utils.ResourceNamespaceUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationSoftwareAccountController {
    @Autowired
    private SimpleSoftwareAccountRepository simpleSoftwareAccountRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/parking-stations/software-accounts/current")
    public ResponseEntity<BaseResponse<SoftwareAccount>> getCurrent() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        SoftwareAccount softwareAccount = simpleSoftwareAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().softwareAccounts(accountId)));
        return ResponseEntity.ok(BaseResponse.success(softwareAccount));
    }

    @GetMapping("/parking-stations/software-accounts/current/api-key")
    public ResponseEntity<BaseResponse<String>> getCurrentAccountApiKey() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        SoftwareAccount softwareAccount = simpleSoftwareAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().softwareAccounts(accountId)));
        return ResponseEntity.ok(BaseResponse.success(softwareAccount.getApiKey()));
    }

    @GetMapping("/parking-stations/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<SoftwareAccount> softwareAccounts = new QueryExecutor<>(mongoTemplate, SoftwareAccount.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KSoftwareAccount.parkingStationId)
                .addCriteriaPart(KSoftwareAccount.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @GetMapping("/parking-stations/{parkingStationId}/software-accounts/{accountId}")
    public ResponseEntity<BaseResponse<SoftwareAccount>> getById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));

        SoftwareAccount softwareAccount = simpleSoftwareAccountRepository.findByIdAndParkingStationId(softwareAccountId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).softwareAccounts(softwareAccountId)));

        return ResponseEntity.ok(BaseResponse.success(softwareAccount));
    }

    @PutMapping("/parking-stations/{parkingStationId}/software-accounts/{accountId}/api-key/refresh")
    public ResponseEntity<BaseResponse<String>> refreshApiKey(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                        Criteria.where(KSoftwareAccount.id).is(softwareAccountId).and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                ),
                UpdateSoftwareAccount.builder().apiKey(UUID.randomUUID().toString()).build(),
                SoftwareAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId).softwareAccounts(softwareAccountId));
        }
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/parking-stations/{parkingStationId}/software-accounts/{accountId}/api-key/authentication")
    public ResponseEntity<BaseResponse<String>> getByApiKeyAuthentication(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException, JsonProcessingException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        SoftwareAccount softwareAccount = simpleSoftwareAccountRepository.findByIdAndParkingStationId(softwareAccountId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).softwareAccounts(softwareAccountId)));
        Principal principal = new Principal();
        principal.setAccountId(softwareAccountId);
        principal.setAccountNameSpace(NS.builder().parkingStations(parkingStationId).softwareAccounts(softwareAccountId).build());
        principal.setApiKey(softwareAccount.getApiKey());
        return ResponseEntity.ok(BaseResponse.success(Principal.join(softwareAccountId, softwareAccount.getApiKey())));
    }

    @PostMapping("/parking-stations/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateSoftwareAccountRequest> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

        List<SoftwareAccount> softwareAccounts = bodies.getData().stream().map(body -> {
            SoftwareAccount account = new SoftwareAccount();
            account.setRns(ResourceNamespaceUtils.generateSoftwareAccountNS(account.getId()));
            account.setUsername(body.getUsername());
            account.setPassword(PasswordUtils.hash(body.getPassword()));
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

    @DeleteMapping("/parking-stations/{parkingStationId}/software-accounts/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().parkingStations(parkingStationId));
        List<SoftwareAccount> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                SoftwareAccount account = simpleSoftwareAccountRepository.findByIdAndParkingStationId(id, parkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).softwareAccounts(id)));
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
