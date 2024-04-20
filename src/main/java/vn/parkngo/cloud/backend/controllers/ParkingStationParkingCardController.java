package vn.parkngo.cloud.backend.controllers;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardUsingStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import javax.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationParkingCardController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/parking-stations/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingCardRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

        String headquarterId = parkingStation.getHeadquarterId();
        List<ParkingCard> parkingCards = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (simpleParkingCardRepository.existsByCode(body.getCode())) {
                    throw new ExistedException(NS.builder().parkingCards().codes(body.getCode()));
                }

                ParkingCard parkingCard = new ParkingCard();

                parkingCard.setHeadquarterId(headquarterId);
                parkingCard.setParkingStationId(parkingStation.getId());

                parkingCard.setType(body.getType());
                parkingCard.setCode(body.getCode());

                parkingCard.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
                parkingCard.setParkingVehicleType(body.getParkingVehicleType());
                parkingCard.setParkingVehicleBrand(body.getParkingVehicleBrand());
                parkingCard.setParkingVehicleColor(body.getParkingVehicleColor());

                parkingCard.setCreatedAt(System.currentTimeMillis());
                parkingCard.setUpdatedAt(System.currentTimeMillis());

                parkingCard.setCustomerPhoneNumber(body.getCustomerPhoneNumber());
                parkingCard.setCustomerName(body.getCustomerName());
                parkingCard.setCustomerFullName(body.getCustomerFullName());
                parkingCard.setCustomerUsername(body.getCustomerUsername());
                parkingCard.setCustomerAddress(body.getCustomerAddress());
                parkingCard.setCustomerEmail(body.getCustomerEmail());

                parkingCard.setActivateStatus(ParkingCardActivateStatus.WAIT_FOR_ACTIVATE);
                parkingCard.setDescription(body.getDescription());
                parkingCard.setUsingStatus(ParkingCardUsingStatus.IN_PARKING_STATION);

                parkingCards.add(parkingCard);
                return BaseResponse.success(parkingCard);
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        List<ParkingCard> savedCards = simpleParkingCardRepository.saveAll(parkingCards);
        // TODO: batch message
        savedCards.forEach(x -> rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, x.getId()));
        if (parkingStation.getIsTspBackSyncEnabled()) {
            savedCards.forEach(x -> rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_CREATE_PARKING_CARD, x.getId()));
        }
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<Integer>> updateMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingCardWithIdRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        String headquarterId = parkingStation.getHeadquarterId();
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingCard.class);
        for (UpdateParkingCardWithIdRequest body : bodies.getData()) {
            String parkingCardId = body.getId();
            Update update = UpdateParkingCard.builder()
                    .headquarterIdIfNotNull(headquarterId)
                    .typeIfNotNull(body.getParkingCardType())
                    .codeIfNotNull(body.getParkingCardCode())
                    .parkingVehiclePlateNumberIfNotNull(body.getParkingVehiclePlateNumber())
                    .parkingVehicleTypeIfNotNull(body.getParkingVehicleType())
                    .customerPhoneNumberIfNotNull(body.getCustomerPhoneNumber())
                    .customerNameIfNotNull(body.getCustomerName())
                    .customerFullNameIfNotNull(body.getCustomerFullName())
                    .customerUsernameIfNotNull(body.getCustomerUsername())
                    .customerAddressIfNotNull(body.getCustomerAddress())
                    .customerEmailIfNotNull(body.getCustomerEmail())
                    .descriptionIfNotNull(body.getDescription())
                    .updatedAt(System.currentTimeMillis())
                    .build();
            bulkOps.updateOne(new Query(
                    Criteria.where(KParkingCard.id).is(parkingCardId).and(KParkingCard.parkingStationId).is(parkingStationId)
            ), update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingCard> parkingCards = new QueryExecutor<>(mongoTemplate, ParkingCard.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingCard.parkingStationId)
                .addCriteriaPart(KParkingCard.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/parking-vehicle-registration-1/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration1(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));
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

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/parking-vehicle-registration-2/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration2(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));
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

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/parking-vehicle-image/file")
    public ResponseEntity<?> getParkingVehicleImage(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));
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

    @PutMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<Long>> updateById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateParkingCardRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        Update update = UpdateParkingCard.builder()
                .typeIfNotNull(body.getType())
                .customerEmailIfNotNull(body.getCustomerEmail())
                .customerNameIfNotNull(body.getCustomerName())
                .customerAddressIfNotNull(body.getCustomerAddress())
                .customerFullNameIfNotNull(body.getCustomerFullName())
                .customerPhoneNumberIfNotNull(body.getCustomerPhoneNumber())
                .parkingVehicleTypeIfNotNull(body.getParkingVehicleType())
                .parkingVehiclePlateNumberIfNotNull(body.getParkingVehiclePlateNumber())
                .parkingVehicleBrandIfNotNull(body.getParkingVehicleBrand())
                .parkingVehicleColorIfNotNull(body.getParkingVehicleColor())
                .descriptionIfNotNull(body.getDescription())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingStation.id).is(parkingCardId).and(KParkingCard.parkingStationId).is(parkingStationId)
        ), update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId));
        rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, parkingCardId);
        if (parkingStation.getIsTspBackSyncEnabled()) {
            rabbitTemplate.convertAndSend(QueueName.CREATE_USER_VEHICLE_UPDATED_OP_LOG_WHEN_UPDATE_PARKING_CARD, parkingCardId);
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/activate")
    public ResponseEntity<BaseResponse<Long>> activate(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ActivateParkingCardRequest body
    ) throws SafeException {

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

        Update update = UpdateParkingCard.builder()
                .startedAt(body.getStartedAt())
                .registeredMonths(body.getRegisteredMonths())
                .expiredAt(expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                .activateStatus(ParkingCardActivateStatus.ACTIVATED)
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingCard.id).is(parkingCardId).and(KParkingCard.parkingStationId).is(parkingStationId)
        ), update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId));
        rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, parkingCardId);
        if (parkingStation.getIsTspBackSyncEnabled()) {
            rabbitTemplate.convertAndSend(QueueName.CREATE_USER_VEHICLE_UPDATED_OP_LOG_WHEN_UPDATE_PARKING_CARD, parkingCardId);
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().parkingStations(parkingStationId));

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));
        simpleParkingCardRepository.deleteById(parkingCardId);
        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));

        ObjectId fileId = parkingCard.getLastImageInFileId();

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

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));

        ObjectId fileId = parkingCard.getLastImageOutFileId();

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

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));

        ObjectId fileId = parkingCard.getLastOverviewImageInFileId();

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

    @GetMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));

        ObjectId fileId = parkingCard.getLastOverviewImageOutFileId();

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

    @PostMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/parking-station-access-controls")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createAccessParkingStations(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ManyRequest<CreateParkingStationAccessControlRequest> bodies
    ) throws SafeException {
        if (!simpleParkingStationRepository.existsById(parkingStationId)) {
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));
        List<ParkingCardAccessControl> accessControls = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String otherParkingStationId = body.getParkingStationId();
                ParkingStation otherParkingStation = simpleParkingStationRepository.findById(otherParkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(otherParkingStationId)));

                if (nonNull(mongoTemplate.findOne(new Query(
                        Criteria.where(KParkingCardAccessControl.parkingStationId).is(otherParkingStationId).and(KParkingCardAccessControl.parkingCardId).is(parkingCardId)
                ), ParkingCardAccessControl.class))) throw new ParkingCardAccessControlExistedException(parkingCardId, otherParkingStationId);

                ParkingCardAccessControl accessControl = new ParkingCardAccessControl();
                accessControl.setParkingCardId(parkingCard.getId());
                accessControl.setParkingCardCode(parkingCard.getCode());
                accessControl.setParkingStationId(otherParkingStation.getId());
                accessControl.setCreatedAt(System.currentTimeMillis());

                accessControls.add(accessControl);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        mongoTemplate.insertAll(accessControls);

        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/headquarter-access-controls")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createAccessHeadquarters(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ManyRequest<HeadquarterIdRequest> bodies
    ) throws SafeException {
        if (!simpleParkingStationRepository.existsById(parkingStationId)) {
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        }
        List<ParkingCardAccessControl> accessControls = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String otherHeadquarterId = body.getHeadquarterId();

                if (nonNull(mongoTemplate.findOne(new Query(
                        Criteria.where(KParkingCardAccessControl.headquarterId).is(otherHeadquarterId).and(KParkingCardAccessControl.parkingCardId).is(parkingCardId)
                ), ParkingCardAccessControl.class))) throw new ParkingCardAccessControlExistedException(parkingCardId, null, otherHeadquarterId);

                Headquarter otherHeadquarter = mongoTemplate.findById(otherHeadquarterId, Headquarter.class);
                if (isNull(otherHeadquarter)) throw new NotFoundException(NS.builder().headquarters(otherHeadquarterId));
                ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));

                ParkingCardAccessControl accessControl = new ParkingCardAccessControl();
                accessControl.setParkingCardId(parkingCard.getId());
                accessControl.setParkingCardCode(parkingCard.getCode());
                accessControl.setHeadquarterId(otherHeadquarter.getId());
                accessControl.setCreatedAt(System.currentTimeMillis());
                accessControls.add(accessControl);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        mongoTemplate.insertAll(accessControls);

        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
