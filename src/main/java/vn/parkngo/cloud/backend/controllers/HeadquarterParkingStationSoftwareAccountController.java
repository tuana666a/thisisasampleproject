package vn.parkngo.cloud.backend.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mongodb.client.result.DeleteResult;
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
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.PasswordUtils;
import vn.parkngo.cloud.backend.utils.ResourceNamespaceUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationSoftwareAccountController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> findSoftwareAccounts(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/{accountId}")
    public ResponseEntity<BaseResponse<SoftwareAccount>> getSoftwareAccountById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        SoftwareAccount softwareAccount = mongoTemplate.findOne(new Query(
                Criteria.where(KSoftwareAccount.id).is(softwareAccountId)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), SoftwareAccount.class);
        if (isNull(softwareAccount)) throw new NotFoundException(NS.builder()
                .headquarters(headquarterId)
                .parkingStations(parkingStationId)
                .softwareAccounts(softwareAccountId));
        return ResponseEntity.ok(BaseResponse.success(softwareAccount));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/{accountId}/api-key/refresh")
    public ResponseEntity<BaseResponse<String>> refreshSofwareAccountApiKey(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KSoftwareAccount.id).is(softwareAccountId)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), UpdateSoftwareAccount.builder().apiKey(UUID.randomUUID().toString()).build(), SoftwareAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder()
                    .headquarters(headquarterId)
                    .parkingStations(parkingStationId)
                    .softwareAccounts(softwareAccountId));
        }
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/{accountId}/api-key/authentication")
    public ResponseEntity<BaseResponse<String>> getSoftwareAccountApiKeyAuthentication(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException, JsonProcessingException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        SoftwareAccount softwareAccount = mongoTemplate.findOne(new Query(
                Criteria.where(KSoftwareAccount.id).is(softwareAccountId)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), SoftwareAccount.class);
        if (isNull(softwareAccount)) throw new NotFoundException(NS.builder()
                .headquarters(headquarterId)
                .parkingStations(parkingStationId)
                .softwareAccounts(softwareAccountId));
        Principal principal = new Principal();
        principal.setAccountId(softwareAccountId);
        principal.setAccountNameSpace(NS.builder().parkingStations(parkingStationId).softwareAccounts(softwareAccountId).build());
        principal.setApiKey(softwareAccount.getApiKey());
        return ResponseEntity.ok(BaseResponse.success(Principal.join(softwareAccountId, softwareAccount.getApiKey())));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> createManySoftwareAccounts(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateSoftwareAccountRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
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
        mongoTemplate.insertAll(softwareAccounts);
        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/ids")
    public ResponseEntity<BaseResponse<Long>> deleteManySoftwareAccountsByIds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        List<SoftwareAccount> toBeDeleted = new LinkedList<>();
        DeleteResult deleteResult = mongoTemplate.remove(new Query(
                Criteria.where(KSoftwareAccount.id).in(ids)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), SoftwareAccount.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }
}
