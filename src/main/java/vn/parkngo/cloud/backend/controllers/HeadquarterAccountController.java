package vn.parkngo.cloud.backend.controllers;


import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Opts;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserPreferenceRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.HeadquarterUserPreferenceUtils;
import vn.parkngo.cloud.backend.utils.Q;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterAccountController {
    @Autowired
    private SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleHeadquarterUserPreferenceRepository simpleHeadquarterUserPreferenceRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/headquarters/account")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> createOne(
            @Valid @RequestBody CreateHeadquarterUserAccountRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.create().headquarterUsers());
        String username = body.getUsername();
        String headquarterId = body.getHeadquarterId();
        if (isNull(headquarterId)) {
            throw new SafeException("body.headquarterId is required");
        }
        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }
        if (simpleHeadquarterUserAccountRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }
        HeadquarterUserAccount account = new HeadquarterUserAccount();
        account.setUsername(username);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setHeadquarterId(headquarterId);
        account.setPhoneNumber(body.getPhoneNumber());
        account.setName(body.getName());
        account.setEmail(body.getEmail());
        account.setAddress(body.getAddress());
        account.setFullName(body.getFullName());

        HeadquarterUserAccount savedAccount = simpleHeadquarterUserAccountRepository.save(account);
        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @GetMapping("/headquarter-accounts")
    public ResponseEntity<BaseResponse<List<HeadquarterUserAccount>>> findMany(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("List", NS.create().headquarterUsers());
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<HeadquarterUserAccount> accounts = new QueryExecutor<>(mongoTemplate, HeadquarterUserAccount.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @GetMapping("/headquarter-accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> findById(
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.create().headquarterUsers());
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PutMapping("/headquarter-accounts/{accountId}")
    public ResponseEntity<BaseResponse<Long>> updateById(
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.create().headquarterUsers());
        Update update = new Update();
        UpdateHeadquarterUserAccount.phoneNumberIfNotNull(update, body.getPhoneNumber());
        UpdateHeadquarterUserAccount.nameIfNotNull(update, body.getName());
        UpdateHeadquarterUserAccount.fullNameIfNotNull(update, body.getFullName());
        UpdateHeadquarterUserAccount.addressIfNotNull(update, body.getAddress());
        // not allow to update headquarterId, email
        UpdateHeadquarterUserAccount.updatedAt(update, System.currentTimeMillis());
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(accountId), update, HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarterUsers(accountId));

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }


    @PutMapping("/headquarter-accounts/{accountId}/password")
    public ResponseEntity<BaseResponse<Long>> updatePasswordById(
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.create().headquarterUsers());
        String hashedPassword = EncodeUtils.sha256().update(body.getPassword()).hex();
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(accountId),
                UpdateHeadquarterUserAccount.password(hashedPassword),
                HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarterUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarter-accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> deleteById(
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Delete", NS.create().headquarterUsers());
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(otherAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(otherAccountId)));
        simpleHeadquarterUserAccountRepository.delete(account);
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @GetMapping("/headquarter-accounts/current")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> getCurrent() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @GetMapping("/headquarter-accounts/current/allow-page-codes")
    public ResponseEntity<BaseResponse<String>> getCurrentAllowPageCodes() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository.findOne(
                QHeadquarterUserPreference.headquarterUserPreference.headquarterUserAccountId.eq(accountId)
        ).orElseGet(() -> new HeadquarterUserPreference());
        return ResponseEntity.ok(BaseResponse.success(preference.getAllowPageCodes()));
    }

    @GetMapping("/headquarter-accounts/current/default-page-code")
    public ResponseEntity<BaseResponse<String>> getCurrentDefaultPageCode() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        QHeadquarterUserPreference q = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(q.headquarterUserAccountId.eq(account.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(account.getId()));
        return ResponseEntity.ok(BaseResponse.success(preference.getDefaultPageCode()));
    }

    @PutMapping("/headquarter-accounts/current/default-page-code")
    public ResponseEntity<BaseResponse<String>> updateCurrentDefaultPageCode(
            @RequestBody StringValueRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        mongoTemplate.upsert(
                new Query(Criteria.where(UpdateHeadquarterUserPreference.headquarterUserAccountId).is(accountId)),
                UpdateHeadquarterUserPreference.defaultPageCode(body.getValue()),
                HeadquarterUserPreference.class
        );
        return ResponseEntity.ok(BaseResponse.success(body.getValue()));
    }

    @PutMapping("/headquarter-accounts/current/password")
    public ResponseEntity<BaseResponse<?>> changePassword(
            @Valid @RequestBody ChangePasswordRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        String oldHashedPassword = EncodeUtils.sha256().update(body.getOldPassword()).hex();
        String newHashedPassword = EncodeUtils.sha256().update(body.getNewPassword()).hex();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(C.id(accountId).and(UpdateHeadquarterUserAccount.password).is(oldHashedPassword)),
                UpdateHeadquarterUserAccount.password(newHashedPassword),
                HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarterUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarter-accounts/current/avatar/file")
    public ResponseEntity<BaseResponse<Void>> updateAvatarImage_V2(
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        HeadquarterUserAccount headquarterUserAccount = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));

        String fileName = NS.create().endUsers(accountId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(headquarterUserAccount.getAvatarFileId());

        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(accountId),
                UpdateHeadquarterUserAccount.avatarFileId(fileId),
                HeadquarterUserAccount.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarter-accounts/current/avatar/file")
    public ResponseEntity<Resource> getAvatarImage_v2() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        HeadquarterUserAccount headquarterUserAccount = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));

        ObjectId fileId = headquarterUserAccount.getAvatarFileId();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "image/jpeg" : metadata.getString("contentType")))
                .body(resource);
    }

    @PostMapping("/headquarters/{headquarterId}/account")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateHeadquarterUserAccountRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.create().headquarterUsers(headquarterId));
        String username = body.getUsername();

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }

        if (simpleHeadquarterUserAccountRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        HeadquarterUserAccount account = new HeadquarterUserAccount();
        account.setUsername(username);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setHeadquarterId(headquarterId);
        account.setPhoneNumber(body.getPhoneNumber());
        account.setName(body.getName());
        account.setEmail(body.getEmail());
        account.setAddress(body.getAddress());
        account.setFullName(body.getFullName());

        account = simpleHeadquarterUserAccountRepository.save(account);
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PostMapping("/headquarters/{headquarterId}/accounts")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateHeadquarterUserAccountRequest> bodies
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.create().headquarterUsers(headquarterId));

        if (!headquarterService.existsById(headquarterId)) {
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
                account.setHeadquarterId(headquarterId);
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

    @GetMapping("/headquarters/{headquarterId}/accounts")
    public ResponseEntity<BaseResponse<List<HeadquarterUserAccount>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("List", NS.create().headquarterUsers(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<?> ids = new QueryExecutor<>(mongoTemplate, RoleAssociation.class)
                .opts(opts)
                .addCriteriaPart(UpdateRoleAssociation.resourceNameSpace, Config.EQ, NS.create().headquarters(headquarterId).build())
                .find()
                .stream()
                .map(x -> x.getAccountNameSpace())
                .filter(x -> x.startsWith(NS.create().headquarters().build()))
                .map(x -> x.split(NS.DEFAULT_DELIMITER)[1] /* arr[1] seems risky, will improve later */) // TODO: should rename it into DELIMITER state that this will be use accross services
                .collect(Collectors.toList());
        List<HeadquarterUserAccount> accounts = mongoTemplate.find(Q.id.in(ids), HeadquarterUserAccount.class);
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @GetMapping("/headquarters/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> getByAccountId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.create().headquarterUsers(headquarterId));
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, otherAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<Long>> updateAccountById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.create().headquarterUsers(headquarterId));

        Update update = new Update();
        UpdateHeadquarterUserAccount.phoneNumberIfNotNull(update, body.getPhoneNumber());
        UpdateHeadquarterUserAccount.nameIfNotNull(update, body.getName());
        UpdateHeadquarterUserAccount.fullNameIfNotNull(update, body.getFullName());
        UpdateHeadquarterUserAccount.addressIfNotNull(update, body.getAddress());
        UpdateHeadquarterUserAccount.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(otherAccountId).and(UpdateHeadquarterUserAccount.headquarterId).is(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }


    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}/password")
    public ResponseEntity<BaseResponse<Long>> updateAccountPassword(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.create().headquarterUsers(headquarterId));
        String newHashedPassword = EncodeUtils.sha256().update(body.getPassword()).hex();

        Query q = new Query(C.id(otherAccountId).and(UpdateHeadquarterUserAccount.headquarterId).is(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateHeadquarterUserAccount.password(newHashedPassword), HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}/allow-page-codes")
    public ResponseEntity<BaseResponse<?>> updateAllowPageCodes(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody StringValueRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.create().headquarters(headquarterId));
        simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, otherAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        mongoTemplate.upsert(
                new Query(Criteria.where(UpdateHeadquarterUserPreference.headquarterUserAccountId).is(otherAccountId)),
                UpdateHeadquarterUserPreference.allowPageCodes(body.getValue()),
                HeadquarterUserPreference.class
        );
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/accounts/{accountId}/allow-page-codes")
    public ResponseEntity<BaseResponse<String>> getAllowPageCodes(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.create().headquarters(headquarterId));
        simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, otherAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository.findOne(
                QHeadquarterUserPreference.headquarterUserPreference.headquarterUserAccountId.eq(otherAccountId)
        ).orElseGet(() -> new HeadquarterUserPreference());
        return ResponseEntity.ok(BaseResponse.success(preference.getAllowPageCodes()));
    }

    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}/default-page-code")
    public ResponseEntity<BaseResponse<String>> updateDefaultPageCode(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId,
            @RequestBody StringValueRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.create().headquarters(headquarterId));
        HeadquarterUserAccount otherAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, otherAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        mongoTemplate.upsert(new Query(Criteria.where(UpdateHeadquarterUserPreference.headquarterUserAccountId).is(otherAccountId)),
                UpdateHeadquarterUserPreference.defaultPageCode(body.getValue()),
                HeadquarterUserPreference.class
        );
        return ResponseEntity.ok(BaseResponse.success(body.getValue()));
    }

    @GetMapping("/headquarters/{headquarterId}/accounts/{accountId}/default-page-code")
    public ResponseEntity<BaseResponse<String>> getDefaultPageCode(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.create().headquarters(headquarterId));
        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, otherAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));
        QHeadquarterUserPreference q = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(q.headquarterUserAccountId.eq(existAccount.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(existAccount.getId()));
        return ResponseEntity.ok(BaseResponse.success(preference.getDefaultPageCode()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> deleteByAccountId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Delete", NS.create().headquarters(headquarterId));
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, otherAccountId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).accounts(otherAccountId)));

        simpleHeadquarterUserAccountRepository.deleteById(otherAccountId);

        return ResponseEntity.ok(BaseResponse.success(account));
    }
}
