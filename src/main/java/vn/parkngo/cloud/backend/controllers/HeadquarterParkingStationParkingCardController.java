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
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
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
public class HeadquarterParkingStationParkingCardController {
    private @Autowired AuthService authService;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired GridFsTemplate gridFsTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyCards(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingCardRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        if (isNull(mongoTemplate.findById(headquarterId, Headquarter.class))) throw new NotFoundException(NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<ParkingCard> parkingCards = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String code = body.getCode();
                if (nonNull(mongoTemplate.findOne(new Query(Criteria.where(KParkingCard.code).is(code)), ParkingCard.class))) {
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
        mongoTemplate.insertAll(parkingCards);
        // TODO: batch message
        parkingCards.forEach(x -> rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, x.getId()));
        if (parkingStation.getIsTspBackSyncEnabled()) {
            parkingCards.forEach(x -> rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_CREATE_PARKING_CARD, x.getId()));
        }
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-card")
    public ResponseEntity<BaseResponse<ParkingCard>> createOneCard(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingCardRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        String code = body.getCode();
        if (nonNull(mongoTemplate.findOne(new Query(Criteria.where(KParkingCard.code).is(code)), ParkingCard.class))) {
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
        mongoTemplate.save(parkingCard);
        rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, parkingCard.getId());
        if (parkingStation.getIsTspBackSyncEnabled()) {
            rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_CREATE_PARKING_CARD, parkingCard.getId());
        }
        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> findCards(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingCard> parkingCards = new QueryExecutor<>(mongoTemplate, ParkingCard.class)
                .opts(opts)
                .addDropKey(KParkingCard.parkingStationId, KParkingCard.headquarterId)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addCriteriaPart(KParkingCard.parkingStationId, Operator.EQ, parkingStationId)
                .addCriteriaPart(KParkingCard.headquarterId, Operator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<Long>> updateCardById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateParkingCardRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        Update update = UpdateParkingCard.builder()
                .customerNameIfNotNull(body.getCustomerName())
                .customerAddressIfNotNull(body.getCustomerAddress())
                .customerFullNameIfNotNull(body.getCustomerFullName())
                .customerEmailIfNotNull(body.getCustomerEmail())
                .customerPhoneNumberIfNotNull(body.getCustomerPhoneNumber())
                .parkingVehiclePlateNumberIfNotNull(body.getParkingVehiclePlateNumber())
                .parkingVehicleTypeIfNotNull(body.getParkingVehicleType())
                .parkingVehicleBrandIfNotNull(body.getParkingVehicleBrand())
                .parkingVehicleColorIfNotNull(body.getParkingVehicleColor())
                .typeIfNotNull(body.getType())
                .descriptionIfNotNull(body.getDescription())
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingCard.id).is(parkingCardId)
                        .and(KParkingCard.parkingStationId).is(parkingStationId)
                        .and(KParkingCard.headquarterId).is(headquarterId)
        ), update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));
        }
        rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, parkingCardId);
        if (parkingStation.getIsTspBackSyncEnabled()) {
            rabbitTemplate.convertAndSend(QueueName.CREATE_USER_VEHICLE_UPDATED_OP_LOG_WHEN_UPDATE_PARKING_CARD, parkingCardId);
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/activate")
    public ResponseEntity<BaseResponse<Long>> activateCardById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ActivateParkingCardRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

        Update update = UpdateParkingCard.builder()
                .startedAt(body.getStartedAt())
                .registeredMonths(body.getRegisteredMonths())
                .expiredAt(expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                .activateStatus(ParkingCardActivateStatus.ACTIVATED)
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingCard.id).is(parkingCardId)
                        .and(KParkingCard.parkingStationId).is(parkingStationId)
                        .and(KParkingCard.headquarterId).is(headquarterId))
                , update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> deleteCardById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));

        ParkingCard parkingCard = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingCard.headquarterId).is(headquarterId)
                        .and(KParkingCard.parkingStationId).is(parkingStationId)
                        .and(KParkingCard.id).is(parkingCardId)
        ), ParkingCard.class);
        if (isNull(parkingCard)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));

        mongoTemplate.remove(parkingCard);

        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingCard parkingCard = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingCard.headquarterId).is(headquarterId)
                        .and(KParkingCard.parkingStationId).is(parkingStationId)
                        .and(KParkingCard.id).is(parkingCardId)
        ), ParkingCard.class);
        if (isNull(parkingCard)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingCard parkingCard = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingCard.headquarterId).is(headquarterId)
                        .and(KParkingCard.parkingStationId).is(parkingStationId)
                        .and(KParkingCard.id).is(parkingCardId)
        ), ParkingCard.class);
        if (isNull(parkingCard)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingCard parkingCard = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingCard.headquarterId).is(headquarterId)
                        .and(KParkingCard.parkingStationId).is(parkingStationId)
                        .and(KParkingCard.id).is(parkingCardId)
        ), ParkingCard.class);
        if (isNull(parkingCard)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingCard parkingCard = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingCard.headquarterId).is(headquarterId)
                        .and(KParkingCard.parkingStationId).is(parkingStationId)
                        .and(KParkingCard.id).is(parkingCardId)
        ), ParkingCard.class);
        if (isNull(parkingCard)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingCards(parkingCardId));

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

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyNotifications(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateNotificationRequest> bodies
    ) throws SafeException {
        List<ParkingStationNotification> notifications = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
                }
                ParkingStationNotification notification = new ParkingStationNotification();
                notification.setTitle(body.getTitle());
                notification.setBody(body.getBody());
                notification.setHeadquarterId(headquarterId);
                notification.setData(body.getData());
                notification.setCreatedAt(System.currentTimeMillis());
                notification.setNotifyAt(body.getNotifyAt());
                notification.setImage(body.getImage());
                notifications.add(notification);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(notifications);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
