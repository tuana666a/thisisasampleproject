package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.*;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

@RestController
@RequestMapping("/api/end-users")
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

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private @Autowired MongoTemplate mongoTemplate;

    @PutMapping("/{otherAccountId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @NotNullObjectId @PathVariable("otherAccountId") String otherAccountId,
            @Valid @RequestBody UpdateEndUserRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);

        if (!otherAccountId.equals(accountId)) {
            throw new ForbiddenException("ACCESS_OTHER_ACCOUNT");
        }

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(otherAccountObjectId),
                new Update().set(UEndUserAccount.address, body.getAddress())
                        .set(UEndUserAccount.name, body.getName())
                        .set(UEndUserAccount.fullName, body.getFullName()),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(otherAccountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @PutMapping("/{otherAccountId}/headquarter-id")
    public ResponseEntity<BaseResponse<Long>> setHeadquarterId(
            @NotNullObjectId @PathVariable("otherAccountId") String otherAccountId,
            @Valid @RequestBody HeadquarterIdRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        // TODO check privilege
        ObjectId otherAccountObjectId = ObjectIdUtils.force(otherAccountId);
        ObjectId headquarterObjectId = ObjectIdUtils.force(body.getHeadquarterId());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(otherAccountObjectId),
                new Update().set(UEndUserAccount.headquarterId, headquarterObjectId),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(otherAccountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @GetMapping("/current")
    public ResponseEntity<BaseResponse<EndUserAccount>> getCurrentUserByToken() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(ObjectIdUtils.force(accountId))
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

        return ResponseEntity.ok(BaseResponse.success(endUserAccount));
    }

    @PutMapping("/current/password")
    public ResponseEntity<BaseResponse<Long>> changePassword(
            @Valid @RequestBody ChangePasswordRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        String hashedOldPassword = EncodeUtils.sha256().update(body.getOldPassword()).hex();
        String hashedNewPassword = EncodeUtils.sha256().update(body.getNewPassword()).hex();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(CCriteria.idIs(accountObjectId).and(UEndUserAccount.password).is(hashedOldPassword)),
                Update.update(UEndUserAccount.password, hashedNewPassword),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @PutMapping("/current")
    public ResponseEntity<BaseResponse<Long>> updateCurrent(
            @Valid @RequestBody UpdateEndUserRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(accountObjectId),
                new Update().set(UEndUserAccount.address, body.getAddress())
                        .set(UEndUserAccount.name, body.getName())
                        .set(UEndUserAccount.email, body.getEmail())
                        .set(UEndUserAccount.fullName, body.getFullName()),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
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

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

        String fileName = NS.create().endUsers(accountId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(endUserAccount.getAvatarFileId());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(accountObjectId),
                Update.update(UEndUserAccount.avatarFileId, fileId),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/current/citizen-id-card-1/file")
    public ResponseEntity<BaseResponse<Void>> updateCitizenIdCard1_V2(
            @RequestParam("file") MultipartFile file
    ) throws IOException, SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

        String filename = NS.create().endUsers(accountId).build() + "/citizen-id-card-1";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(endUserAccount.getCitizenIdCardFileId1());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(accountObjectId),
                Update.update(UEndUserAccount.citizenIdCardFileId1, fileId),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/current/citizen-id-card-2/file")
    public ResponseEntity<BaseResponse<Void>> updateCitizenIdCard2_V2(
            @RequestParam("file") MultipartFile file
    ) throws IOException, SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

        String fileName = NS.create().endUsers(accountId).build() + "/citizen-id-card-2";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(endUserAccount.getCitizenIdCardFileId2());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(accountObjectId),
                Update.update(UEndUserAccount.citizenIdCardFileId2, fileId),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/current/avatar/file")
    public ResponseEntity<Resource> getAvatarImage_v2() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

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

    @GetMapping("/current/citizen-id-card-1/file")
    public ResponseEntity<Resource> getCitizenIdCard1_V2() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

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

    @GetMapping("/current/citizen-id-card-2/file")
    public ResponseEntity<Resource> getCitizenIdCard2_V2() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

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

    @PutMapping("/current/parking-station-id")
    public ResponseEntity<BaseResponse<Long>> setParkingStationId(
            @Valid @RequestBody UpdateEndUserParkingStationIdRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(body.getParkingStationId());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(accountObjectId),
                new Update().set(UEndUserAccount.parkingStationId, parkingStationObjectId),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @DeleteMapping("/current")
    public ResponseEntity<BaseResponse<?>> selfDelete() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        // TODO check privilege
        ObjectId endUserAccountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(endUserAccountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        endUserAccount.setIsDeleted(true);
        simpleEndUserAccountRepository.save(endUserAccount);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/current/headquarter-id")
    public ResponseEntity<BaseResponse<Long>> setCurrentHeadquarterId(
            @Valid @RequestBody HeadquarterIdRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId headquarterObjectId = ObjectIdUtils.force(body.getHeadquarterId());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(accountObjectId),
                new Update().set(UEndUserAccount.headquarterId, headquarterObjectId),
                EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.create().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }

    @GetMapping("/current/preference")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> current() throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountObjectId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountObjectId));

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/current/preference/default-parking-card-id")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateDefaultParkingCardId(
            @Valid @RequestBody UpdateEndUserPreferenceDefaultParkingCardIdRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountObjectId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountObjectId));
        endUserAccountPreference.setDefaultParkingCardId(ObjectIdUtils.force(body.getDefaultParkingCardId()));
        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/current/preference/is-quick-login-with-fingerprint")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateQuickLoginWithFingerprint(
            @Valid @RequestBody UpdateEnabledRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountObjectId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountObjectId));
        endUserAccountPreference.setEnableQuickLoginWithFingerprint(body.isEnabled());
        endUserAccountPreference = simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/current/preference/parking-vehicles")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateParkingVehicles(
            @Valid @RequestBody UpdateEndUserPreferenceParkingVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountObjectId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountObjectId));
        endUserAccountPreference.setParkingVehicles(body.getParkingVehicles());
        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PostMapping("/current/preference/parking-vehicles")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> createParkingVehicles(
            @Valid @RequestBody CreateParkingVehicleRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountObjectId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountObjectId));
        ParkingVehicle parkingVehicle = new ParkingVehicle();

        parkingVehicle.setType(body.getType());
        parkingVehicle.setPlateNumber(body.getPlateNumber());
        endUserAccountPreference.getParkingVehicles().add(parkingVehicle); // @tuana9a I'm sure that array is not null

        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PutMapping("/current/preference/language")
    public ResponseEntity<BaseResponse<EndUserAccountPreference>> updateLanguage(
            @Valid @RequestBody UpdateLanguageRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccountPreference endUserAccountPreference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(accountObjectId)
                .orElse(EndUserPreferenceUtils.createWithAccountId(accountObjectId));
        endUserAccountPreference.setLanguage(body.getLanguage());
        simpleEndUserAccountPreferenceRepository.save(endUserAccountPreference);

        return ResponseEntity.ok(BaseResponse.success(endUserAccountPreference));
    }

    @PostMapping("/current/firebase-messaging-token")
    public ResponseEntity<BaseResponse<?>> createOne(
            @RequestBody TokenRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        EndUserFirebaseMessagingToken token = new EndUserFirebaseMessagingToken();
        token.setEndUserAccountId(accountObjectId);
        token.setToken(body.getToken());

        if (simpleEndUserFirebaseMessagingTokenRepository.existsByEndUserAccountIdAndToken(accountObjectId, body.getToken())) {
            throw new ExistedException(NS.create().tokens(body.getToken()));
        }

        simpleEndUserFirebaseMessagingTokenRepository.save(token);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/current/firebase-messaging-tokens")
    public ResponseEntity<BaseResponse<List<EndUserFirebaseMessagingToken>>> getTokens() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        List<EndUserFirebaseMessagingToken> tokens = simpleEndUserFirebaseMessagingTokenRepository.findByEndUserAccountId(accountObjectId);
        return ResponseEntity.ok(BaseResponse.success(tokens));
    }

    @PostMapping("/current/firebase-messaging-token/delete")
    public ResponseEntity<BaseResponse<Integer>> deleteByToken(@RequestBody TokenRequest body) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        QEndUserFirebaseMessagingToken q = QEndUserFirebaseMessagingToken.endUserFirebaseMessagingToken;
        Iterator<EndUserFirebaseMessagingToken> i = simpleEndUserFirebaseMessagingTokenRepository.findAll(q.endUserAccountId.eq(accountObjectId)).iterator();
        List<EndUserFirebaseMessagingToken> toBeDeleted = new LinkedList<>();
        while (i.hasNext()) {
            EndUserFirebaseMessagingToken token = i.next();
            if (token.getToken().equals(body.getToken())) {
                toBeDeleted.add(token);
            }
        }
        simpleEndUserFirebaseMessagingTokenRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(toBeDeleted.size()));
    }
}
