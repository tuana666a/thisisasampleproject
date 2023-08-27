package vn.parkngo.cloud.backend.controllers;


import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;
import vn.parkngo.cloud.backend.models.HeadquarterUserPreference;
import vn.parkngo.cloud.backend.models.QHeadquarterUserAccount;
import vn.parkngo.cloud.backend.models.QHeadquarterUserPreference;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserPreferenceRepository;
import vn.parkngo.cloud.backend.services.HeadquarterAccountService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.HeadquarterUserPreferenceUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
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
    private IAutoMapper autoMapper;

    @Autowired
    private HeadquarterAccountService headquarterAccountService;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleHeadquarterUserPreferenceRepository simpleHeadquarterUserPreferenceRepository;

    @GetMapping()
    public ResponseEntity<BaseResponse<List<HeadquarterUserAccountResponse>>> findMany() throws NotImplementedException {
        throw new NotImplementedException("findAccounts");
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> findById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_SEE_OTHER_ACCOUNT");
        }

        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(otherAccountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(otherAccountId)));

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(account, HeadquarterUserAccountResponse.class)));
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> updateById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody UpdateHeadquarterUserAccountRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_UPDATE_OTHER_ACCOUNT");
        }

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(otherAccountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(otherAccountId)));

        if (body.getPhoneNumber() != null) existAccount.setPhoneNumber(body.getPhoneNumber());
        if (body.getName() != null) existAccount.setName(body.getName());
        if (body.getFullName() != null) existAccount.setFullName(body.getFullName());
        if (body.getAddress() != null) existAccount.setAddress(body.getAddress());
        // not allow to update headquarterId, email
        existAccount.setUpdatedAt(System.currentTimeMillis());
        HeadquarterUserAccount headquarterUserAccount = headquarterAccountService.save(existAccount);

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(headquarterUserAccount, HeadquarterUserAccountResponse.class)));
    }


    @PutMapping("/{accountId}/password")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> updatePasswordById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody PasswordRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_UPDATE_OTHER_ACCOUNT_PASSWORD");
        }

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(otherAccountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(otherAccountId)));

        existAccount.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        HeadquarterUserAccount headquarterUserAccount = headquarterAccountService.save(existAccount);

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(headquarterUserAccount, HeadquarterUserAccountResponse.class)));
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> deleteById(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        if (!accountId.equals(otherAccountId)) {
            throw new ForbiddenException("CAN_NOT_DELETE_OTHER_ACCOUNT");
        }

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(otherAccountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(otherAccountId)));

        headquarterAccountService.delete(existAccount);

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(existAccount, HeadquarterUserAccountResponse.class)));
    }

    @GetMapping("/current")
    public ResponseEntity<BaseResponse<HeadquarterUserAccountResponse>> getCurrent() throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(accountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(account, HeadquarterUserAccountResponse.class)));
    }

    @GetMapping("/current/allow-page-codes")
    public ResponseEntity<BaseResponse<String>> getCurrentAllowPageCodes() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(accountId))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));
        return ResponseEntity.ok(BaseResponse.success(headquarterAccountService.findAllowPageCodes(PermissionService.createAccountNS(account), String.valueOf(account.getId()))));
    }

    @GetMapping("/current/default-page-code")
    public ResponseEntity<BaseResponse<String>> getCurrentDefaultPageCode() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(accountId))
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
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findById(ObjectIdUtils.requireObjectId(accountId))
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
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);

        HeadquarterUserAccount existAccount = simpleHeadquarterUserAccountRepository
                .findOne(QHeadquarterUserAccount.headquarterUserAccount.id.eq(accountObjectId)
                        .and(QHeadquarterUserAccount.headquarterUserAccount.password.eq(EncodeUtils.sha256().update(body.getOldPassword()).hex())))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarterUsers(accountId)));

        existAccount.setPassword(EncodeUtils.sha256().update(body.getNewPassword()).hex());
        simpleHeadquarterUserAccountRepository.save(existAccount);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/current/avatar/file")
    public ResponseEntity<BaseResponse<Void>> updateAvatarImage_V2(
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);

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

        headquarterUserAccount.setAvatarFileId(fileId);

        simpleHeadquarterUserAccountRepository.save(headquarterUserAccount);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/current/avatar/file")
    public ResponseEntity<Resource> getAvatarImage_v2() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);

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
