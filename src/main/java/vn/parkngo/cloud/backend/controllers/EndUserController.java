package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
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
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountPreferenceRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserFirebaseMessagingTokenRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.EndUserPreferenceUtils;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class EndUserController {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserAccountPreferenceRepository simpleEndUserAccountPreferenceRepository;

    @Autowired
    private SimpleEndUserFirebaseMessagingTokenRepository simpleEndUserFirebaseMessagingTokenRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/end-users")
    public ResponseEntity<BaseResponse<List<EndUserAccount>>> findEndUsers(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("List", NS.builder().endUsers());
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<EndUserAccount> accounts = new QueryExecutor<>(mongoTemplate, EndUserAccount.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @PutMapping("/end-users/{accountId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody UpdateEndUserRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().endUsers());
        Update update = UpdateEndUserAccount.builder()
                .address(body.getAddress())
                .name(body.getName())
                .fullName(body.getFullName())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)), update, EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @PutMapping("/end-users/{accountId}/headquarter-id")
    public ResponseEntity<BaseResponse<Long>> setHeadquarterId(
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody HeadquarterIdRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().endUsers());
        String headquarterId = body.getHeadquarterId();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)),
                UpdateEndUserAccount.builder().headquarterId(headquarterId).build(),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @GetMapping("/end-users/current")
    public ResponseEntity<BaseResponse<EndUserAccount>> getCurrentUserByToken() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        return ResponseEntity.ok(BaseResponse.success(endUserAccount));
    }

    @PutMapping("/end-users/current/password")
    public ResponseEntity<BaseResponse<Long>> changePassword(
            @Valid @RequestBody ChangePasswordRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        String hashedOldPassword = PasswordUtils.hash(body.getOldPassword());
        String hashedNewPassword = PasswordUtils.hash(body.getNewPassword());

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KEndUserAccount.id).is(accountId).and(KEndUserAccount.password).is(hashedOldPassword)
        ), UpdateEndUserAccount.builder().password(hashedNewPassword).build(), EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @PutMapping("/end-users/current")
    public ResponseEntity<BaseResponse<Long>> updateCurrent(
            @Valid @RequestBody UpdateEndUserRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        Update update = UpdateEndUserAccount.builder()
                .address(body.getAddress())
                .name(body.getName())
                .email(body.getEmail())
                .fullName(body.getFullName())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)), update, EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @PutMapping("/end-users/current/avatar/file")
    public ResponseEntity<BaseResponse<Void>> updateAvatarImage_V2(
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        String fileName = NS.builder().endUsers(accountId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(endUserAccount.getAvatarFileId());

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)),
                UpdateEndUserAccount.builder().avatarFileId(fileId).build(),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/end-users/current/citizen-id-card-1/file")
    public ResponseEntity<BaseResponse<Void>> updateCitizenIdCard1_V2(
            @RequestParam("file") MultipartFile file
    ) throws IOException, SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        String filename = NS.builder().endUsers(accountId).build() + "/citizen-id-card-1";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(endUserAccount.getCitizenIdCardFileId1());

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)),
                UpdateEndUserAccount.builder().citizenIdCardFileId1(fileId).build(),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/end-users/current/citizen-id-card-2/file")
    public ResponseEntity<BaseResponse<Void>> updateCitizenIdCard2_V2(
            @RequestParam("file") MultipartFile file
    ) throws IOException, SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        String fileName = NS.builder().endUsers(accountId).build() + "/citizen-id-card-2";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(endUserAccount.getCitizenIdCardFileId2());

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)),
                UpdateEndUserAccount.builder().citizenIdCardFileId2(fileId).build(),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/end-users/current/avatar/file")
    public ResponseEntity<Resource> getAvatarImage_v2() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        ObjectId fileId = endUserAccount.getAvatarFileId();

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

    @GetMapping("/end-users/current/citizen-id-card-1/file")
    public ResponseEntity<Resource> getCitizenIdCard1_V2() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        ObjectId fileId = endUserAccount.getCitizenIdCardFileId1();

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

    @GetMapping("/end-users/current/citizen-id-card-2/file")
    public ResponseEntity<Resource> getCitizenIdCard2_V2() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        ObjectId fileId = endUserAccount.getCitizenIdCardFileId2();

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

    @PutMapping("/end-users/current/parking-station-id")
    public ResponseEntity<BaseResponse<Long>> setParkingStationId(
            @Valid @RequestBody UpdateEndUserParkingStationIdRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        String parkingStationId = body.getParkingStationId();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)),
                UpdateEndUserAccount.builder().parkingStationId(parkingStationId).build(),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @DeleteMapping("/end-users/current")
    public ResponseEntity<BaseResponse<?>> selfDelete() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        // TODO check privilege
        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));
        endUserAccount.setIsDeleted(true);
        simpleEndUserAccountRepository.save(endUserAccount);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/end-users/current/headquarter-id")
    public ResponseEntity<BaseResponse<Long>> setCurrentHeadquarterId(
            @Valid @RequestBody HeadquarterIdRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        String headquarterId = body.getHeadquarterId();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KEndUserAccount.id).is(accountId)),
                UpdateEndUserAccount.builder().headquarterId(headquarterId).build(),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @GetMapping("/end-users/current/preference")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> current() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountId));

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/end-users/current/preference/default-parking-card-id")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateDefaultParkingCardId(
            @Valid @RequestBody UpdateEndUserPreferenceDefaultParkingCardIdRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountId));
        endUserAccountPreference.setDefaultParkingCardId(body.getDefaultParkingCardId());
        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/end-users/current/preference/is-quick-login-with-fingerprint")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateQuickLoginWithFingerprint(
            @Valid @RequestBody UpdateEnabledRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountId));
        endUserAccountPreference.setEnableQuickLoginWithFingerprint(body.getEnabled());
        endUserAccountPreference = simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/end-users/current/preference/parking-vehicles")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateParkingVehicles(
            @Valid @RequestBody UpdateEndUserPreferenceParkingVehiclesRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountId));
        endUserAccountPreference.setParkingVehicles(body.getParkingVehicles());
        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PostMapping("/end-users/current/preference/parking-vehicles")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> createParkingVehicles(
            @Valid @RequestBody CreateParkingVehicleRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountId));
        ParkingVehicle parkingVehicle = new ParkingVehicle();

        parkingVehicle.setType(body.getType());
        parkingVehicle.setPlateNumber(body.getPlateNumber());
        endUserAccountPreference.getParkingVehicles().add(parkingVehicle); // @tuana9a I'm sure that array is not null

        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/end-users/current/preference/language")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateLanguage(
            @Valid @RequestBody UpdateLanguageRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountId));
        endUserAccountPreference.setLanguage(body.getLanguage());
        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PostMapping("/end-users/current/firebase-messaging-token")
    public ResponseEntity<BaseResponse<?>> createOne(
            @RequestBody TokenRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserFirebaseMessagingToken token = new EndUserFirebaseMessagingToken();
        token.setEndUserAccountId(accountId);
        token.setToken(body.getToken());

        if (simpleEndUserFirebaseMessagingTokenRepository.existsByEndUserAccountIdAndToken(accountId, body.getToken())) {
            throw new ExistedException(NS.builder().tokens(body.getToken()));
        }

        simpleEndUserFirebaseMessagingTokenRepository.save(token);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/end-users/current/firebase-messaging-tokens")
    public ResponseEntity<BaseResponse<List<EndUserFirebaseMessagingToken>>> getTokens() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        List<EndUserFirebaseMessagingToken> tokens = simpleEndUserFirebaseMessagingTokenRepository.findByEndUserAccountId(accountId);
        return ResponseEntity.ok(BaseResponse.success(tokens));
    }

    @PostMapping("/end-users/current/firebase-messaging-token/delete")
    public ResponseEntity<BaseResponse<Integer>> deleteByToken(@RequestBody TokenRequest body) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        List<EndUserFirebaseMessagingToken> firebaseTokens = mongoTemplate.find(new Query(
                Criteria.where(KEndUserFirebaseMessagingToken.token).is(body.getToken())
                        .and(KEndUserFirebaseMessagingToken.endUserAccountId).is(accountId)
        ), EndUserFirebaseMessagingToken.class);
        simpleEndUserFirebaseMessagingTokenRepository.deleteAll(firebaseTokens);
        return ResponseEntity.ok(BaseResponse.success(firebaseTokens.size()));
    }
}
