package vn.parkngo.cloud.backend.controllers;


import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.BulkOperations;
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
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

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

    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/headquarters/account")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> createOne(
            @Valid @RequestBody CreateHeadquarterUserAccountRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarterUsers());
        String username = body.getUsername();
        String headquarterId = body.getHeadquarterId();
        if (isNull(headquarterId)) {
            throw new SafeException("body.headquarterId is required");
        }
        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }
        if (simpleHeadquarterUserAccountRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }
        HeadquarterUserAccount account = new HeadquarterUserAccount();
        account.setUsername(username);
        account.setPassword(PasswordUtils.hash(body.getPassword()));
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
        authService.hasActionName("List", NS.builder().headquarterUsers());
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
        authService.hasActionName("Get", NS.builder().headquarterUsers());
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PutMapping("/headquarter-accounts/{accountId}")
    public ResponseEntity<BaseResponse<Long>> updateById(
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarterUsers());
        Update update = UpdateHeadquarterUserAccount.builder()
                .phoneNumberIfNotNull(body.getPhoneNumber())
                .nameIfNotNull(body.getName())
                .fullNameIfNotNull(body.getFullName())
                .addressIfNotNull(body.getAddress())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KHeadquarterUserAccount.id).is(accountId)),
                update,
                HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarterUsers(accountId));

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }


    @PutMapping("/headquarter-accounts/{accountId}/password")
    public ResponseEntity<BaseResponse<Long>> updatePasswordById(
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarterUsers());
        String hashedPassword = PasswordUtils.hash(body.getPassword());
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KHeadquarterUserAccount.id).is(accountId)),
                UpdateHeadquarterUserAccount.builder().password(hashedPassword).build(),
                HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarter-accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> deleteById(
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarterUsers());
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarterUsers(accountId)));
        simpleHeadquarterUserAccountRepository.delete(account);
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @GetMapping("/headquarter-accounts/current")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> getCurrent() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @GetMapping("/headquarter-accounts/current/allow-page-codes")
    // TODO: shouldn't use this api, use /headquarters/id/accounts/current/allow-page-codes instead
    public ResponseEntity<BaseResponse<String>> getCurrentAllowPageCodes() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        String accountNameSpace = AuthService.getCurrentPrincipal().getAccountNameSpace();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (roleAssociations.isEmpty()) {
            return ResponseEntity.ok(BaseResponse.success(""));
        }
        RoleAssociation roleAssociation = roleAssociations.get(0);
        return ResponseEntity.ok(BaseResponse.success(roleAssociation.getAllowPageCodes())
                .message("shouldn't use this api, use GET /api/headquarters/{id}/accounts/current/allow-page-codes instead"));
    }

    @GetMapping("/headquarter-accounts/current/default-page-code")
    public ResponseEntity<BaseResponse<String>> getCurrentDefaultPageCode() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        String accountNameSpace = AuthService.getCurrentPrincipal().getAccountNameSpace();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (roleAssociations.isEmpty()) {
            return ResponseEntity.ok(BaseResponse.success(""));
        }
        RoleAssociation roleAssociation = roleAssociations.get(0);
        return ResponseEntity.ok(BaseResponse.success(roleAssociation.getDefaultPageCode())
                .message("shouldn't use this api, use GET /api/headquarters/{id}/accounts/current/allow-page-codes instead"));
    }

    @PutMapping("/headquarter-accounts/current/default-page-code")
    public ResponseEntity<BaseResponse<String>> updateCurrentDefaultPageCode(
            @RequestBody StringValueRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        String accountNameSpace = AuthService.getCurrentPrincipal().getAccountNameSpace();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String defaultPageCode = body.getValue();
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (roleAssociations.isEmpty()) {
            RoleAssociation roleAssociation = new RoleAssociation();
            roleAssociation.setAccountNameSpace(accountNameSpace);
            roleAssociation.setResourceNameSpace(resourceNameSpace);
            roleAssociation.setResourceType(NS.HEADQUARTER);
            roleAssociation.setRoleName("Guest");
            roleAssociation.setDefaultPageCode(defaultPageCode);
            mongoTemplate.save(roleAssociation);
            return ResponseEntity.ok(BaseResponse.success(defaultPageCode));
        }
        String roleAssociationId = roleAssociations.get(0).getId();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KRoleAssociation.id).is(roleAssociationId)),
                UpdateRoleAssociation.builder().defaultPageCode(defaultPageCode).build(),
                RoleAssociation.class
        );
        return ResponseEntity.ok(BaseResponse.success(defaultPageCode));
    }

    @PutMapping("/headquarter-accounts/current/password")
    public ResponseEntity<BaseResponse<?>> changePassword(
            @Valid @RequestBody ChangePasswordRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        String oldHashedPassword = PasswordUtils.hash(body.getOldPassword());
        String newHashedPassword = PasswordUtils.hash(body.getNewPassword());

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KHeadquarterUserAccount.id).is(accountId).and(KHeadquarterUserAccount.password).is(oldHashedPassword)
        ), UpdateHeadquarterUserAccount.builder().password(newHashedPassword).build(), HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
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
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarterUsers(accountId)));

        String fileName = NS.builder().endUsers(accountId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(headquarterUserAccount.getAvatarFileId());

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KHeadquarterUserAccount.id).is(accountId)),
                UpdateHeadquarterUserAccount.builder().avatarFileId(fileId).build(),
                HeadquarterUserAccount.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarter-accounts/current/avatar/file")
    public ResponseEntity<Resource> getAvatarImage_v2() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        HeadquarterUserAccount headquarterUserAccount = simpleHeadquarterUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarterUsers(accountId)));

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
        authService.hasActionName("Post", NS.builder().headquarterUsers(headquarterId));
        String username = body.getUsername();

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }

        if (simpleHeadquarterUserAccountRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        HeadquarterUserAccount account = new HeadquarterUserAccount();
        account.setUsername(username);
        account.setPassword(PasswordUtils.hash(body.getPassword()));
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
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyAccounts(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateHeadquarterUserAccountRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarterUsers(headquarterId));

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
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
                account.setPassword(PasswordUtils.hash(body.getPassword()));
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
        authService.hasActionName("List", NS.builder().headquarters(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<HeadquarterUserAccount> accounts = new QueryExecutor<>(mongoTemplate, HeadquarterUserAccount.class)
                .opts(opts)
                .addDropKey(KHeadquarterUserAccount.headquarterId)
                .addCriteriaPart(KHeadquarterUserAccount.headquarterId, Operator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @GetMapping("/headquarters/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> getByAccountId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarterUsers(headquarterId));
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).accounts(accountId)));

        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<Long>> updateAccountById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarterUsers(headquarterId));

        Update update = UpdateHeadquarterUserAccount.builder()
                .phoneNumberIfNotNull(body.getPhoneNumber())
                .nameIfNotNull(body.getName())
                .fullNameIfNotNull(body.getFullName())
                .addressIfNotNull(body.getAddress())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KHeadquarterUserAccount.id).is(accountId).and(KHeadquarterUserAccount.headquarterId).is(headquarterId)
        ), update, HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).accounts(accountId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }


    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}/password")
    public ResponseEntity<BaseResponse<Long>> updateAccountPassword(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarterUsers(headquarterId));
        String newHashedPassword = PasswordUtils.hash(body.getPassword());
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KHeadquarterUserAccount.id).is(accountId).and(KHeadquarterUserAccount.headquarterId).is(headquarterId)
        ), UpdateHeadquarterUserAccount.builder().password(newHashedPassword).build(), HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).accounts(accountId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}/allow-page-codes")
    public ResponseEntity<BaseResponse<String>> updateAllowPageCodes(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody StringValueRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        String accountNameSpace = NS.builder().headquarterUsers(accountId).build();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        String allowPageCodes = body.getValue();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (roleAssociations.isEmpty()) {
            RoleAssociation roleAssociation = new RoleAssociation();
            roleAssociation.setAccountNameSpace(accountNameSpace);
            roleAssociation.setResourceNameSpace(resourceNameSpace);
            roleAssociation.setResourceType(NS.HEADQUARTER);
            roleAssociation.setRoleName("Guest");
            roleAssociation.setAllowPageCodes(allowPageCodes);
            mongoTemplate.save(roleAssociation);
            return ResponseEntity.ok(BaseResponse.success(allowPageCodes));
        }
        String roleAssociationId = roleAssociations.get(0).getId();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KRoleAssociation.id).is(roleAssociationId)),
                UpdateRoleAssociation.builder().allowPageCodes(allowPageCodes).build(),
                RoleAssociation.class
        );
        return ResponseEntity.ok(BaseResponse.success(allowPageCodes));
    }

    @GetMapping("/headquarters/{headquarterId}/accounts/{accountId}/allow-page-codes")
    public ResponseEntity<BaseResponse<String>> getAllowPageCodes(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        String accountNameSpace = NS.builder().headquarterUsers(accountId).build();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (roleAssociations.isEmpty()) {
            return ResponseEntity.ok(BaseResponse.success(""));
        }
        RoleAssociation roleAssociation = roleAssociations.get(0);
        return ResponseEntity.ok(BaseResponse.success(roleAssociation.getAllowPageCodes()));
    }

    @PutMapping("/headquarters/{headquarterId}/accounts/{accountId}/default-page-code")
    public ResponseEntity<BaseResponse<String>> updateDefaultPageCode(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId,
            @RequestBody StringValueRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        String accountNameSpace = NS.builder().headquarterUsers(accountId).build();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        String defaultPageCode = body.getValue();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (roleAssociations.isEmpty()) {
            RoleAssociation roleAssociation = new RoleAssociation();
            roleAssociation.setAccountNameSpace(accountNameSpace);
            roleAssociation.setResourceNameSpace(resourceNameSpace);
            roleAssociation.setResourceType(NS.HEADQUARTER);
            roleAssociation.setRoleName("Guest");
            roleAssociation.setDefaultPageCode(defaultPageCode);
            mongoTemplate.save(roleAssociation);
            return ResponseEntity.ok(BaseResponse.success(defaultPageCode));
        }
        String roleAssociationId = roleAssociations.get(0).getId();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KRoleAssociation.id).is(roleAssociationId)),
                UpdateRoleAssociation.builder().defaultPageCode(defaultPageCode).build(),
                RoleAssociation.class
        );
        return ResponseEntity.ok(BaseResponse.success(defaultPageCode));
    }

    @GetMapping("/headquarters/{headquarterId}/accounts/{accountId}/default-page-code")
    public ResponseEntity<BaseResponse<String>> getDefaultPageCode(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        String accountNameSpace = NS.builder().headquarterUsers(accountId).build();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (roleAssociations.isEmpty()) {
            return ResponseEntity.ok(BaseResponse.success(""));
        }
        RoleAssociation roleAssociation = roleAssociations.get(0);
        return ResponseEntity.ok(BaseResponse.success(roleAssociation.getDefaultPageCode()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/accounts/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> deleteByAccountId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByHeadquarterIdAndId(headquarterId, accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).accounts(accountId)));
        // TODO: delete role association also
        simpleHeadquarterUserAccountRepository.deleteById(accountId);
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @GetMapping("/headquarter-accounts/{accountId}/role-associations")
    public ResponseEntity<BaseResponse<List<RoleAssociation>>> getAccountRoleAssociations(
            @PathVariable("accountId") String accountId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarterUsers());
        String accountNameSpace = NS.builder().headquarterUsers(accountId).build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
        ), RoleAssociation.class);
        return ResponseEntity.ok(BaseResponse.success(roleAssociations));
    }

    @GetMapping("/headquarter-accounts/current/role-associations")
    public ResponseEntity<BaseResponse<List<RoleAssociation>>> getCurrentPermissions() throws SafeException {
        String accountNameSpace = AuthService.getCurrentPrincipal().getAccountNameSpace();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
        ), RoleAssociation.class);
        return ResponseEntity.ok(BaseResponse.success(roleAssociations));
    }

    @GetMapping("/headquarter-accounts/current/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> getCurrentHeadquarters() throws SafeException {
        String accountNameSpace = AuthService.getCurrentPrincipal().getAccountNameSpace();
        List<String> ids = mongoTemplate.find(new Query(
                        Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
                                .and(KRoleAssociation.resourceType).is(NS.HEADQUARTER)
                ), RoleAssociation.class)
                .stream()
                .map(x -> x.getResourceNameSpace().split(NS.DELIMITER)[1]) // looks risky
                .collect(Collectors.toList());
        List<Headquarter> headquarters = mongoTemplate.find(new Query(Criteria.where(KHeadquarter.id).in(ids)), Headquarter.class);
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @PostMapping("/headquarters/{headquarterId}/accounts/{accountId}/role-association")
    public ResponseEntity<BaseResponse<?>> createRoleAssociation(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody CreateRoleAssociationRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        String resourceNameSpace = NS.builder().headquarters(headquarterId).build();
        RoleAssociation roleAssociation = new RoleAssociation();
        roleAssociation.setAccountNameSpace(NS.builder().headquarterUsers(accountId).build());
        roleAssociation.setRoleName(body.getRoleName());
        roleAssociation.setAllowActionNames(body.getAllowActionNames());
        roleAssociation.setAllowPageCodes(body.getAllowPageCodes());
        roleAssociation.setResourceNameSpace(resourceNameSpace);
        roleAssociation.setResourceType(NS.HEADQUARTER);
        return ResponseEntity.ok(BaseResponse.success(roleAssociation));
    }

    @PostMapping("/headquarters/{headquarterId}/role-associations")
    public ResponseEntity<BaseResponse<?>> createManyRoleAssociations(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateRoleAssociationRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, RoleAssociation.class);
        String resourceNameSpace = NS.builder().headquarters(headquarterId).build();
        bodies.getData().forEach(body -> {
            RoleAssociation roleAssociation = new RoleAssociation();
            roleAssociation.setAccountNameSpace(body.getAccountNameSpace());
            roleAssociation.setRoleName(body.getRoleName());
            roleAssociation.setResourceNameSpace(resourceNameSpace);
            roleAssociation.setAllowActionNames(body.getAllowActionNames());
            roleAssociation.setAllowPageCodes(body.getAllowPageCodes());
            roleAssociation.setResourceType(NS.HEADQUARTER);
            bulkOps.insert(roleAssociation);
        });
        bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success());
    }

    @DeleteMapping("/headquarters/{headquarterId}/role-associations/ids")
    public ResponseEntity<BaseResponse<?>> deleteManyByIds(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @Size(min = 1, max = 10) @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        String resourceNameSpace = NS.builder().headquarters(headquarterId).build();
        DeleteResult deleteResult = mongoTemplate.remove(new Query(
                Criteria.where(KRoleAssociation.id).in(ids).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/role-associations/{id}")
    public ResponseEntity<BaseResponse<?>> deleteOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("id") String id
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        String resourceNameSpace = NS.builder().headquarters(headquarterId).build();
        DeleteResult deleteResult = mongoTemplate.remove(new Query(
                Criteria.where(KRoleAssociation.id).is(id).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }
}
