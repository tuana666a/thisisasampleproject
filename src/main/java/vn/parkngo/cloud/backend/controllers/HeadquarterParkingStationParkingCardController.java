package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Opts;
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

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardUsingStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.ExistedException;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UpdateParkingCard;
import vn.parkngo.cloud.backend.models.UpdateParkingStation;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.C;

import javax.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterParkingStationParkingCardController {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;
    private @Autowired AuthService authService;


    @PostMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingCardRequest> bodies
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = Optional.ofNullable(mongoTemplate.findOne(new Query(C.id(parkingStationId).and(UpdateParkingStation.headquarterId).is(headquarterId)), ParkingStation.class))
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));
        List<ParkingCard> parkingCards = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!headquarterService.existsById(headquarterId)) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId));
                }

                if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
                }

                if (simpleParkingCardRepository.existsByCode(body.getCode())) {
                    throw new ExistedException(NS.builder().parkingCards().codes(body.getCode()));
                }

                ParkingCard parkingCard = new ParkingCard();
                parkingCard.setHeadquarterId(headquarterId);
                parkingCard.setParkingStationId(parkingStationId);

                parkingCard.setType(body.getType());
                parkingCard.setCode(body.getCode());

                parkingCard.setParkingVehicleType(body.getParkingVehicleType());
                parkingCard.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
                parkingCard.setParkingVehicleBrand(body.getParkingVehicleBrand());
                parkingCard.setParkingVehicleColor(body.getParkingVehicleColor());

                parkingCard.setCustomerPhoneNumber(body.getCustomerPhoneNumber());
                parkingCard.setCustomerName(body.getCustomerName());
                parkingCard.setCustomerAddress(body.getCustomerAddress());
                parkingCard.setCustomerFullName(body.getCustomerFullName());
                parkingCard.setCustomerEmail(body.getCustomerEmail());

                parkingCard.setDescription(body.getDescription());
                parkingCard.setActivateStatus(ParkingCardActivateStatus.WAIT_FOR_ACTIVATE);

                parkingCard.setCreatedAt(System.currentTimeMillis());
                parkingCard.setUpdatedAt(System.currentTimeMillis());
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

    @PostMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-card")
    public ResponseEntity<BaseResponse<ParkingCard>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingCardRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = Optional.ofNullable(mongoTemplate.findOne(new Query(C.id(parkingStationId).and(UpdateParkingStation.headquarterId).is(headquarterId)), ParkingStation.class))
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));

        if (simpleParkingCardRepository.existsByCode(body.getCode())) {
            throw new ExistedException(NS.builder().parkingCards().codes(body.getCode()));
        }

        ParkingCard parkingCard = new ParkingCard();
        parkingCard.setHeadquarterId(headquarterId);
        parkingCard.setParkingStationId(parkingStationId);

        parkingCard.setType(body.getType());
        parkingCard.setCode(body.getCode());

        parkingCard.setParkingVehicleType(body.getParkingVehicleType());
        parkingCard.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
        parkingCard.setParkingVehicleBrand(body.getParkingVehicleBrand());
        parkingCard.setParkingVehicleColor(body.getParkingVehicleColor());

        parkingCard.setCustomerPhoneNumber(body.getCustomerPhoneNumber());
        parkingCard.setCustomerName(body.getCustomerName());
        parkingCard.setCustomerAddress(body.getCustomerAddress());
        parkingCard.setCustomerFullName(body.getCustomerFullName());
        parkingCard.setCustomerEmail(body.getCustomerEmail());

        parkingCard.setDescription(body.getDescription());
        parkingCard.setActivateStatus(ParkingCardActivateStatus.WAIT_FOR_ACTIVATE);

        parkingCard.setCreatedAt(System.currentTimeMillis());
        parkingCard.setUpdatedAt(System.currentTimeMillis());
        parkingCard.setUsingStatus(ParkingCardUsingStatus.IN_PARKING_STATION);
        parkingCard = simpleParkingCardRepository.save(parkingCard);
        rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, parkingCard.getId());
        if (parkingStation.getIsTspBackSyncEnabled()) {
            rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_CREATE_PARKING_CARD, parkingCard.getId());
        }
        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingCard> parkingCards = new QueryExecutor<>(mongoTemplate, ParkingCard.class)
                .opts(opts)
                .addDropKey(UpdateParkingCard.parkingStationId, UpdateParkingCard.headquarterId)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addCriteriaPart(UpdateParkingCard.parkingStationId, Config.EQ, parkingStationId)
                .addCriteriaPart(UpdateParkingCard.headquarterId, Config.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateParkingCardRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = Optional.ofNullable(mongoTemplate.findOne(new Query(C.id(parkingStationId).and(UpdateParkingStation.headquarterId).is(headquarterId)), ParkingStation.class))
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));

        Update update = new Update();

        UpdateParkingCard.customerNameIfNotNull(update, body.getCustomerName());
        UpdateParkingCard.customerAddressIfNotNull(update, body.getCustomerAddress());
        UpdateParkingCard.customerFullNameIfNotNull(update, body.getCustomerFullName());
        UpdateParkingCard.customerEmailIfNotNull(update, body.getCustomerEmail());
        UpdateParkingCard.customerPhoneNumberIfNotNull(update, body.getCustomerPhoneNumber());

        UpdateParkingCard.parkingVehiclePlateNumberIfNotNull(update, body.getParkingVehiclePlateNumber());
        UpdateParkingCard.parkingVehicleTypeIfNotNull(update, body.getParkingVehicleType());
        UpdateParkingCard.parkingVehicleBrandIfNotNull(update, body.getParkingVehicleBrand());
        UpdateParkingCard.parkingVehicleColorIfNotNull(update, body.getParkingVehicleColor());

        UpdateParkingCard.typeIfNotNull(update, body.getType());
        UpdateParkingCard.descriptionIfNotNull(update, body.getDescription());

        UpdateParkingCard.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(parkingCardId)
                .and(UpdateParkingCard.parkingStationId).is(parkingStationId)
                .and(UpdateParkingCard.headquarterId).is(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));
        }
        rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, parkingCardId);
        if (parkingStation.getIsTspBackSyncEnabled()) {
            rabbitTemplate.convertAndSend(QueueName.CREATE_USER_VEHICLE_UPDATED_OP_LOG_WHEN_UPDATE_PARKING_CARD, parkingCardId);
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/activate")
    public ResponseEntity<BaseResponse<Long>> activate(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ActivateParkingCardRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.builder().headquarters(headquarterId));

        LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

        Update update = new Update();
        UpdateParkingCard.startedAt(update, body.getStartedAt());
        UpdateParkingCard.registeredMonths(update, body.getRegisteredMonths());
        UpdateParkingCard.expiredAt(update, expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        UpdateParkingCard.activateStatus(update, ParkingCardActivateStatus.ACTIVATED);
        UpdateParkingCard.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(parkingCardId)
                .and(UpdateParkingCard.parkingStationId).is(parkingStationId)
                .and(UpdateParkingCard.headquarterId).is(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Delete", NS.builder().headquarters(headquarterId));

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findByHeadquarterIdAndParkingStationIdAndId(headquarterId, parkingStationId, parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId)));

        simpleParkingCardRepository.deleteById(parkingCard.getId());

        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findByHeadquarterIdAndParkingStationIdAndId(headquarterId, parkingStationId, parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId)));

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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findByHeadquarterIdAndParkingStationIdAndId(headquarterId, parkingStationId, parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId)));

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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findByHeadquarterIdAndParkingStationIdAndId(headquarterId, parkingStationId, parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId)));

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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));

        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findByHeadquarterIdAndParkingStationIdAndId(headquarterId, parkingStationId, parkingCardId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId)));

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
}
