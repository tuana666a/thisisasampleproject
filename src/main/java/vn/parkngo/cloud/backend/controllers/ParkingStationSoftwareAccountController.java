package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationSoftwareAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateSoftwareAccountRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.ParkingStationSoftwareAccountResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationSoftwareAccountRepository;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaRequest;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationSoftwareAccountController {
    @Autowired
    private SimpleParkingStationSoftwareAccountRepository simpleParkingStationSoftwareAccountRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private IAutoMapper autoMapper;

    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<ParkingStationSoftwareAccountResponse>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, AutoMapperException, QueryResolverException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingStationSoftwareAccount> softwareAccounts = new QueryExecutor<>(ParkingStationSoftwareAccount.class)
                .queries(queries)
                .dropKey("parkingStationId")
                .and(CriteriaRequest.from("parkingStationId", "==", parkingStationObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convertList(softwareAccounts, ParkingStationSoftwareAccountResponse.class)));
    }

    @GetMapping("/{parkingStationId}/software-accounts/{accountId}")
    public ResponseEntity<BaseResponse<ParkingStationSoftwareAccountResponse>> getById(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("accountId") String softwareAccountId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId softwareAccountObjectId = ObjectIdUtils.requireObjectId(softwareAccountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStationSoftwareAccount account = simpleParkingStationSoftwareAccountRepository.findByIdAndParkingStationId(softwareAccountObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().softwareAccounts(softwareAccountId)));

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(account, ParkingStationSoftwareAccountResponse.class)));
    }

    @PostMapping("/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<ParkingStationSoftwareAccountResponse>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateSoftwareAccountRequest> bodies
    ) throws SafeException, AutoMapperException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingStationSoftwareAccount> softwareAccounts = bodies.getData().stream().map(body -> {
            ParkingStationSoftwareAccount account = new ParkingStationSoftwareAccount();
            account.setUsername(body.getUsername());
            account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
            account.setParkingStationId(parkingStation.getId());
            account.setCreatedAt(System.currentTimeMillis());
            account.setUpdatedAt(System.currentTimeMillis());
            return account;
        }).collect(Collectors.toList());

        simpleParkingStationSoftwareAccountRepository.saveAll(softwareAccounts);

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convertList(softwareAccounts, ParkingStationSoftwareAccountResponse.class)));
    }

    @DeleteMapping("/{parkingStationId}/software-accounts/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingStationSoftwareAccount> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.requireObjectId(id);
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
