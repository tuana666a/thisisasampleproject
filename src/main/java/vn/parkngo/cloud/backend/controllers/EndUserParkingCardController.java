package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.authorizations.EndUserRules;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateAutoPayWithBalanceRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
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

    @GetMapping("/end-users/current/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> getCurrentParkingCards() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (!simpleEndUserAccountRepository.existsById(accountId)) {
            throw new NotFoundException(NS.builder().endUsers(accountId));
        }

        Set<String> parkingCardIds = simpleEndUserHasParkingCardRepository.findByEndUserAccountId(accountId)
                .stream()
                .map(x -> x.getParkingCardId())
                .collect(Collectors.toSet());
        List<ParkingCard> parkingCards = new LinkedList<>();
        for (ParkingCard c : simpleParkingCardRepository.findAllById(parkingCardIds)) {
            parkingCards.add(c);
        }
        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @PutMapping("/end-users/current/parking-cards/{parkingCardId}/parking-vehicle-registration-1/file")
    public ResponseEntity<BaseResponse<Void>> updateVehicleRegistration1_v2(
            @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository
                .findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingCards(parkingCardId)));

        String filename = NS.builder().parkingCards(parkingCardId).build() + "/parking-vehicle-registration-1";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());

        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);
        simpleGridFsService.deleteById(parkingCard.getParkingVehicleRegistrationFileId1());
        mongoTemplate.updateFirst(new Query(Criteria.where(KParkingCard.id).is(parkingCardId)),
                UpdateParkingCard.builder().parkingVehicleRegistrationFileId1(fileId).build(),
                ParkingCard.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/end-users/current/parking-cards/{parkingCardId}/parking-vehicle-registration-2/file")
    public ResponseEntity<BaseResponse<Void>> updateVehicleRegistration2_V2(
            @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingCards(parkingCardId)));

        String filename = NS.builder().parkingCards(parkingCardId).build() + "/parking-vehicle-registration-2";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());

        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);
        simpleGridFsService.deleteById(parkingCard.getParkingVehicleRegistrationFileId2());
        mongoTemplate.updateFirst(new Query(Criteria.where(KParkingCard.id).is(parkingCardId)),
                UpdateParkingCard.builder().parkingVehicleRegistrationFileId2(fileId).build(),
                ParkingCard.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/end-users/current/parking-cards/{parkingCardId}/parking-vehicle-image/file")
    public ResponseEntity<BaseResponse<Void>> updateParkingVehicleImage_V2(
            @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingCards(parkingCardId)));

        String fileName = NS.builder().parkingCards(parkingCardId).build() + "/parking-vehicle-image";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingCard.getParkingVehicleImageFileId());
        mongoTemplate.updateFirst(new Query(Criteria.where(KParkingCard.id).is(parkingCardId)),
                UpdateParkingCard.builder().parkingVehicleImageFileId(fileId).build(),
                ParkingCard.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/end-users/current/parking-cards/{parkingCardId}/auto-pay-with-balance")
    public ResponseEntity<BaseResponse<Long>> updateAutoPayWithBalance(
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateAutoPayWithBalanceRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));
        EndUserRules.requireLevel1(endUserAccount);

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingCard.id).is(parkingCardId)),
                UpdateParkingCard.builder().autoPayWithBalance(body.getAuto()).build(),
                ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingCards(parkingCardId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/end-users/current/parking-cards/{parkingCardId}/parking-vehicle-registration-1/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration1_V2(
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingCards(parkingCardId)));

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

    @GetMapping("/end-users/current/parking-cards/{parkingCardId}/parking-vehicle-registration-2/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration2_V2(
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingCards(parkingCardId)));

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

    @GetMapping("/end-users/current/parking-cards/{parkingCardId}/parking-vehicle-image/file")
    public ResponseEntity<Resource> getParkingVehicleImage_V2(
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingCards(parkingCardId)));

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

    @GetMapping("/end-users/current/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> getById(
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }
        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingCards(parkingCardId)));

        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }


    @GetMapping("/end-users/current/parking-cards/{parkingCardId}/parking-histories")
    public ResponseEntity<BaseResponse<List<ParkingHistory>>> find(
            @PathVariable("parkingCardId") String parkingCardId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        if (!simpleEndUserHasParkingCardRepository.existsByEndUserAccountIdAndParkingCardId(accountId, parkingCardId)) {
            throw new EndUserAccountNotHaveParkingCardException(accountId, parkingCardId);
        }

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingHistory> parkingHistories = new QueryExecutor<>(mongoTemplate, ParkingHistory.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingHistory.parkingCardId)
                .addCriteriaPart(KParkingHistory.parkingCardId, Operator.EQ, parkingCardId)
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }
}
