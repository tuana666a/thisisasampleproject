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
import vn.parkngo.cloud.backend.exceptions.UsernameTakenException;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;
import vn.parkngo.cloud.backend.models.HeadquarterUserPreference;
import vn.parkngo.cloud.backend.models.QHeadquarterUserPreference;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserPreferenceRepository;
import vn.parkngo.cloud.backend.services.HeadquarterAccountService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.HeadquarterUserPreferenceUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaRequest;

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
    private IAutoMapper autoMapper;

    @Autowired
    private HeadquarterAccountService headquarterAccountService;

    @Autowired
    private SimpleHeadquarterUserPreferenceRepository simpleHeadquarterUserPreferenceRepository;

    private @Autowired MongoTemplate mongoTemplate;

    @PostMapping("/{headquarterId}/account")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> createOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateHeadquarterUserAccountRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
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

        HeadquarterUserAccount savedAccount = simpleHeadquarterUserAccountRepository.save(account);
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(savedAccount, HeadquarterUserAccountResponse.class)));
    }

    @PostMapping("/{headquarterId}/accounts")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateHeadquarterUserAccountRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);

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
                return BaseResponse.success(autoMapper.convert(account, HeadquarterUserAccountResponse.class));
            } catch (SafeException e) {
                return e.toResponse();
            } catch (AutoMapperException e) {
                return (BaseResponse.failed().message(e.getMessage()));
            }
        }).collect(Collectors.toList());

        simpleHeadquarterUserAccountRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{headquarterId}/accounts")
    public ResponseEntity<BaseResponse<List<HeadquarterUserAccountResponse>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws AutoMapperException, SafeException, QueryResolverException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        List<HeadquarterUserAccount> headquarterUserAccounts = new QueryExecutor<>(HeadquarterUserAccount.class)
                .dropKey("headquarterId")
                .and(CriteriaRequest.from("headquarterId", "==", headquarterObjectId))
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convertList(headquarterUserAccounts, HeadquarterUserAccountResponse.class)));
    }

    @GetMapping("/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> getByAccountId(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws AutoMapperException, SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(account, HeadquarterUserAccountResponse.class)));
    }

    @PutMapping("/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> updateAccountById(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);
        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        if (body.getPhoneNumber() != null) existAccount.setPhoneNumber(body.getPhoneNumber());
        if (body.getName() != null) existAccount.setName(body.getName());
        if (body.getFullName() != null) existAccount.setFullName(body.getFullName());
        if (body.getAddress() != null) existAccount.setAddress(body.getAddress());
        existAccount.setUpdatedAt(System.currentTimeMillis());
        HeadquarterUserAccount result = simpleHeadquarterUserAccountRepository.save(existAccount);

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(result, HeadquarterUserAccountResponse.class)));
    }


    @PutMapping("/{headquarterId}/accounts/{accountId}/password")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> updateAccountPassword(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);
        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        existAccount.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        HeadquarterUserAccount result = simpleHeadquarterUserAccountRepository.save(existAccount);

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(result, HeadquarterUserAccountResponse.class)));
    }

    @PutMapping("/{headquarterId}/accounts/{accountId}/allow-page-codes")
    public ResponseEntity<BaseResponse<?>> updateAllowPageCodes(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody StringValueRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);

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
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);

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
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);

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
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        QHeadquarterUserPreference q = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(q.headquarterUserAccountId.eq(existAccount.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(existAccount.getId()));
        return ResponseEntity.ok(BaseResponse.success(preference.getDefaultPageCode()));
    }

    @DeleteMapping("/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> deleteByAccountId(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId otherAccountObjectId = ObjectIdUtils.requireObjectId(otherAccountId);
        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterObjectId, otherAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        simpleHeadquarterUserAccountRepository.deleteById(ObjectIdUtils.requireObjectId(otherAccountId));

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(existAccount, HeadquarterUserAccountResponse.class)));
    }
}
