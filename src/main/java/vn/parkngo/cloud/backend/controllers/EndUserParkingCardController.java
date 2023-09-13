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
import vn.parkngo.cloud.backend.authorizations.EndUserRules;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.UParkingCard;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateAutoPayWithBalanceRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.QQuery;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserParkingCardController {

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;

    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    private @Autowired SimpleGridFsService simpleGridFsService;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/current/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> getCurrentParkingCards() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        if (!simpleEndUserAccountRepository.existsById(ObjectIdUtils.force(accountId))) {
            throw new NotFoundException(NS.create().endUsers(accountId));
        }

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        List<ParkingCard> parkingCards = simpleEndUserHasParkingCardRepository.findByEndUserAccountId(accountObjectId)
                .stream()
                .map(x -> {
                    try {
                        return simpleParkingCardRepository.findById(x.getParkingCardId())
                                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(x.getParkingCardId())));
                    } catch (NotFoundException e) {
                        rabbitTemplate.convertAndSend(NS.PARKING_CARD, RoutingKey.NOT_FOUND, x.getParkingCardId().toString());
                    }
                    return null;
                })
                .filter(x -> x != null)
                .collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @PutMapping("/current/parking-cards/{parkingCardId}/parking-vehicle-registration-1/file")
    public ResponseEntity<BaseResponse<Void>> updateVehicleRegistration1_v2(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        String filename = NS.create().parkingCards(parkingCardId).build() + "/parking-vehicle-registration-1";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());

        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);
        simpleGridFsService.deleteById(parkingCard.getParkingVehicleRegistrationFileId1());
        mongoTemplate.updateFirst(QQuery.idIs(parkingCardObjectId),
                new Update().set(UParkingCard.parkingVehicleRegistrationFileId1, fileId),
                ParkingCard.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/current/parking-cards/{parkingCardId}/parking-vehicle-registration-2/file")
    public ResponseEntity<BaseResponse<Void>> updateVehicleRegistration2_V2(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        String filename = NS.create().parkingCards(parkingCardId).build() + "/parking-vehicle-registration-2";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());

        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);
        simpleGridFsService.deleteById(parkingCard.getParkingVehicleRegistrationFileId2());
        mongoTemplate.updateFirst(QQuery.idIs(parkingCardObjectId),
                new Update().set(UParkingCard.parkingVehicleRegistrationFileId2, fileId),
                ParkingCard.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/current/parking-cards/{parkingCardId}/parking-vehicle-image/file")
    public ResponseEntity<BaseResponse<Void>> updateParkingVehicleImage_V2(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        String fileName = NS.create().parkingCards(parkingCardId).build() + "/parking-vehicle-image";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingCard.getParkingVehicleImageFileId());
        mongoTemplate.updateFirst(QQuery.idIs(parkingCardObjectId),
                new Update().set(UParkingCard.parkingVehicleImageFileId, fileId),
                ParkingCard.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/current/parking-cards/{parkingCardId}/auto-pay-with-balance")
    public ResponseEntity<BaseResponse<Long>> updateAutoPayWithBalance(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateAutoPayWithBalanceRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingCardObjectId),
                Update.update(UParkingCard.autoPayWithBalance, body.getAuto()),
                ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingCards(parkingCardId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/current/parking-cards/{parkingCardId}/parking-vehicle-registration-1/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration1_V2(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        ObjectId fileId = parkingCard.getParkingVehicleRegistrationFileId1();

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

    @GetMapping("/current/parking-cards/{parkingCardId}/parking-vehicle-registration-2/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration2_V2(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        ObjectId fileId = parkingCard.getParkingVehicleRegistrationFileId2();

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

    @GetMapping("/current/parking-cards/{parkingCardId}/parking-vehicle-image/file")
    public ResponseEntity<Resource> getParkingVehicleImage_V2(
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        ObjectId fileId = parkingCard.getParkingVehicleImageFileId();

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

    @GetMapping("/current/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> getById(
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountObjectId, parkingCardObjectId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }
        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }

}
