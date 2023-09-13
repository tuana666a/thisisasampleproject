package vn.parkngo.cloud.backend.controllers;


import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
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
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.*;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/headquarter-accounts")
@Validated
public class HeadquarterAccountController {
    @Autowired
    private SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private HeadquarterAccountService headquarterAccountService;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleHeadquarterUserPreferenceRepository simpleHeadquarterUserPreferenceRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping()
    public ResponseEntity<BaseResponse<List<HeadquarterUserAccountResponse>>> findMany() throws NotImplementedException {
        throw new NotImplementedException("findAccounts");
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> findById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_SEE_OTHER_ACCOUNT");
        }

        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.force(otherAccountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(otherAccountId)));

        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<BaseResponse<Long>> updateById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);
        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_UPDATE_OTHER_ACCOUNT");
        }

        Update update = new Update();
        if (body.getPhoneNumber() != null) update.set(UHeadquarterUserAccount.phoneNumber, body.getPhoneNumber());
        if (body.getName() != null) update.set(UHeadquarterUserAccount.name, body.getName());
        if (body.getFullName() != null) update.set(UHeadquarterUserAccount.fullName, body.getFullName());
        if (body.getAddress() != null) update.set(UHeadquarterUserAccount.address, body.getAddress());
        // not allow to update headquarterId, email
        update.set(UHeadquarterUserAccount.updatedAt, System.currentTimeMillis());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(otherAccountObjectId), update, HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarterUsers(otherAccountId));

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }


    @PutMapping("/{accountId}/password")
    public ResponseEntity<BaseResponse<Long>> updatePasswordById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);
        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_UPDATE_OTHER_ACCOUNT_PASSWORD");
        }
        String hashedPassword = EncodeUtils.sha256().update(body.getPassword()).hex();
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(otherAccountObjectId),
                Update.update(UHeadquarterUserAccount.password, hashedPassword),
                HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarterUsers(otherAccountId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> deleteById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_DELETE_OTHER_ACCOUNT");
        }

        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.force(otherAccountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(otherAccountId)));

        headquarterAccountService.delete(account);

        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @GetMapping("/current")
    public ResponseEntity<BaseResponse<HeadquarterUserAccount>> getCurrent() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.force(accountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(account));
    }

    @GetMapping("/current/allow-page-codes")
    public ResponseEntity<BaseResponse<String>> getCurrentAllowPageCodes() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.force(accountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(headquarterAccountService.findAllowPageCodes(PermissionService.createAccountNS(account), String.valueOf(account.getId()))));
    }

    @GetMapping("/current/default-page-code")
    public ResponseEntity<BaseResponse<String>> getCurrentDefaultPageCode() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.force(accountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        QHeadquarterUserPreference q = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(q.headquarterUserAccountId.eq(account.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(account.getId()));
        return ResponseEntity.ok(BaseResponse.success(preference.getDefaultPageCode()));
    }

    @PutMapping("/current/default-page-code")
    public ResponseEntity<BaseResponse<String>> updateCurrentDefaultPageCode(
            @RequestBody StringValueRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.force(accountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        QHeadquarterUserPreference q = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(q.headquarterUserAccountId.eq(account.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(account.getId()));
        preference.setDefaultPageCode(body.getValue());
        simpleHeadquarterUserPreferenceRepository.save(preference);
        return ResponseEntity.ok(BaseResponse.success(preference.getDefaultPageCode()));
    }

    @PutMapping("/current/password")
    public ResponseEntity<BaseResponse<?>> changePassword(
            @Valid @RequestBody ChangePasswordRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        String oldHashedPassword = EncodeUtils.sha256().update(body.getOldPassword()).hex();
        String newHashedPassword = EncodeUtils.sha256().update(body.getNewPassword()).hex();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(CCriteria.idIs(accountObjectId).and(UHeadquarterUserAccount.password).is(oldHashedPassword)),
                Update.update(UHeadquarterUserAccount.password, newHashedPassword),
                HeadquarterUserAccount.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarterUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/current/avatar/file")
    public ResponseEntity<BaseResponse<Void>> updateAvatarImage_V2(
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        HeadquarterUserAccount headquarterUserAccount = simpleHeadquarterUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));

        String fileName = NS.create().endUsers(accountId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(headquarterUserAccount.getAvatarFileId());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(accountObjectId),
                Update.update(UHeadquarterUserAccount.avatarFileId, fileId),
                HeadquarterUserAccount.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/current/avatar/file")
    public ResponseEntity<Resource> getAvatarImage_v2() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        HeadquarterUserAccount headquarterUserAccount = simpleHeadquarterUserAccountRepository.findById(accountObjectId)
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
}
