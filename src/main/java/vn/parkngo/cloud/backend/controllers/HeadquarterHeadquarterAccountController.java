package vn.parkngo.cloud.backend.controllers;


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
import vn.parkngo.cloud.backend.exceptions.UsernameTakenException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;
import vn.parkngo.cloud.backend.models.HeadquarterUserPreference;
import vn.parkngo.cloud.backend.models.QHeadquarterUserPreference;
import vn.parkngo.cloud.backend.models.UHeadquarterUserAccount;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserPreferenceRepository;
import vn.parkngo.cloud.backend.services.HeadquarterAccountService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.*;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterHeadquarterAccountController {
    @Autowired
    private SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private HeadquarterAccountService headquarterAccountService;

    @Autowired
    private SimpleHeadquarterUserPreferenceRepository simpleHeadquarterUserPreferenceRepository;

    private @Autowired MongoTemplate mongoTemplate;

    @PostMapping("/{headquarterId}/account")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> createOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateHeadquarterUserAccountRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        String username = body.getUsername();

        if (!headquarterService.existsById(headquarterObjectId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }

        if (simpleHeadquarterUserAccountRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        HeadquarterUserAccount account = new HeadquarterUserAccount();
        account.setUsername(username);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setHeadquarterId(headquarterObjectId);
        account.setPhoneNumber(body.getPhoneNumber());
        account.setName(body.getName());
        account.setEmail(body.getEmail());
        account.setAddress(body.getAddress());
        account.setFullName(body.getFullName());

        account = simpleHeadquarterUserAccountRepository.save(account);
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PostMapping("/{headquarterId}/accounts")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateHeadquarterUserAccountRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        if (!headquarterService.existsById(headquarterObjectId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }

        List<HeadquarterUserAccount> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String username = body.getUsername();

                if (simpleHeadquarterUserAccountRepository.existsByUsername(username)) {
                    throw new UsernameTakenException(username);
                }

                HeadquarterUserAccount account = new HeadquarterUserAccount();
                account.setUsername(username);
                account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
                account.setHeadquarterId(headquarterObjectId);
                account.setPhoneNumber(body.getPhoneNumber());
                account.setName(body.getName());
                account.setEmail(body.getEmail());
                account.setAddress(body.getAddress());
                account.setFullName(body.getFullName());

                toBeInserted.add(account);
                return BaseResponse.success(account);
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleHeadquarterUserAccountRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{headquarterId}/accounts")
    public ResponseEntity<BaseResponse<List<HeadquarterUserAccount>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<HeadquarterUserAccount> accounts = new QueryExecutor<>(HeadquarterUserAccount.class)
                .builder(new QueryBuilder().dropKey(UHeadquarterUserAccount.headquarterId)
                        .and(CriteriaBuilder.from(UHeadquarterUserAccount.headquarterId, "==", headquarterObjectId))
                        .queries(queries)
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @GetMapping("/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> getByAccountId(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PutMapping("/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<Long>> updateAccountById(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);

        Update update = new Update();
        if (body.getPhoneNumber() != null) update.set(UHeadquarterUserAccount.phoneNumber, body.getPhoneNumber());
        if (body.getName() != null) update.set(UHeadquarterUserAccount.name, body.getName());
        if (body.getFullName() != null) update.set(UHeadquarterUserAccount.fullName, body.getFullName());
        if (body.getAddress() != null) update.set(UHeadquarterUserAccount.address, body.getAddress());
        update.set(UHeadquarterUserAccount.updatedAt, System.currentTimeMillis());

        Query q = new Query(CCriteria.idIs(otherAccountObjectId).and(UHeadquarterUserAccount.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }


    @PutMapping("/{headquarterId}/accounts/{accountId}/password")
    public ResponseEntity<BaseResponse<Long>> updateAccountPassword(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);
        String newHashedPassword = EncodeUtils.sha256().update(body.getPassword()).hex();

        Query q = new Query(CCriteria.idIs(otherAccountObjectId).and(UHeadquarterUserAccount.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, Update.update(UHeadquarterUserAccount.password, newHashedPassword), HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/accounts/{accountId}/allow-page-codes")
    public ResponseEntity<BaseResponse<?>> updateAllowPageCodes(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody StringValueRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        headquarterAccountService.updateAllowPageCodes(PermissionService.createAccountNS(existAccount), String.valueOf(existAccount.getId()), body.getValue());
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{headquarterId}/accounts/{accountId}/allow-page-codes")
    public ResponseEntity<BaseResponse<String>> getAllowPageCodes(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        return ResponseEntity.ok(BaseResponse.success(headquarterAccountService.findAllowPageCodes(PermissionService.createAccountNS(existAccount), String.valueOf(existAccount.getId()))));
    }

    @PutMapping("/{headquarterId}/accounts/{accountId}/default-page-code")
    public ResponseEntity<BaseResponse<String>> updateDefaultPageCode(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @RequestBody StringValueRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        QHeadquarterUserPreference q = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(q.headquarterUserAccountId.eq(existAccount.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(existAccount.getId()));
        preference.setDefaultPageCode(body.getValue());
        simpleHeadquarterUserPreferenceRepository.save(preference);
        return ResponseEntity.ok(BaseResponse.success(preference.getDefaultPageCode()));
    }

    @GetMapping("/{headquarterId}/accounts/{accountId}/default-page-code")
    public ResponseEntity<BaseResponse<String>> getDefaultPageCode(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        QHeadquarterUserPreference q = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(q.headquarterUserAccountId.eq(existAccount.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(existAccount.getId()));
        return ResponseEntity.ok(BaseResponse.success(preference.getDefaultPageCode()));
    }

    @DeleteMapping("/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> deleteByAccountId(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        simpleHeadquarterUserAccountRepository.deleteById(ObjectIdUtils.force(otherAccountId));

        return ResponseEntity.ok(BaseResponse.success(account));
    }
}
