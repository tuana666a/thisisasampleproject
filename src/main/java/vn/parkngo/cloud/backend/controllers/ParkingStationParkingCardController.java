package vn.parkngo.cloud.backend.controllers;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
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
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.ExistedException;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UParkingCard;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.CCriteria;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/parking-stations")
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

    @PostMapping("/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingCardRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        ObjectId headquarterId = parkingStation.getHeadquarterId();
        List<ParkingCard> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (simpleParkingCardRepository.existsByCode(body.getCode())) {
                    throw new ExistedException(NS.create().parkingCards().codes(body.getCode()));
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

                toBeInserted.add(parkingCard);
                return BaseResponse.success(parkingCard);
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        List<ParkingCard> savedCards = simpleParkingCardRepository.saveAll(toBeInserted);
        savedCards.forEach(x -> rabbitTemplate.convertAndSend(NS.PARKING_CARD, RoutingKey.CREATED, x));
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PutMapping("/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<Integer>> updateMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingCardWithIdRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        ObjectId headquarterId = parkingStation.getHeadquarterId();
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingCard.class);
        for (UpdateParkingCardWithIdRequest body : bodies.getData()) {
            ObjectId parkingCardObjectId = ObjectIdUtils.force(body.getId());
            Update update = new Update();
            if (headquarterId != null) update.set(UParkingCard.headquarterId, headquarterId);
            if (body.getParkingCardType() != null) update.set(UParkingCard.type, body.getParkingCardType());
            if (body.getParkingCardCode() != null) update.set(UParkingCard.code, body.getParkingCardCode());
            if (body.getParkingVehiclePlateNumber() != null) update.set(UParkingCard.parkingVehiclePlateNumber, body.getParkingVehiclePlateNumber());
            if (body.getParkingVehicleType() != null) update.set(UParkingCard.parkingVehicleType, body.getParkingVehicleType());
            if (body.getCustomerPhoneNumber() != null) update.set(UParkingCard.customerPhoneNumber, body.getCustomerPhoneNumber());
            if (body.getCustomerName() != null) update.set(UParkingCard.customerName, body.getCustomerName());
            if (body.getCustomerFullName() != null) update.set(UParkingCard.customerFullName, body.getCustomerFullName());
            if (body.getCustomerUsername() != null) update.set(UParkingCard.customerUsername, body.getCustomerUsername());
            if (body.getCustomerAddress() != null) update.set(UParkingCard.customerAddress, body.getCustomerAddress());
            if (body.getCustomerEmail() != null) update.set(UParkingCard.customerEmail, body.getCustomerEmail());
            if (body.getDescription() != null) update.set(UParkingCard.description, body.getDescription());
            update.set(UParkingCard.updatedAt, System.currentTimeMillis());

            Query q = new Query(CCriteria.idIs(parkingCardObjectId).and(UParkingCard.parkingStationId).is(parkingStationObjectId));
            bulkOps.updateOne(q, update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @GetMapping("/{parkingStationId}/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingCard> parkingCards = new QueryExecutor<>(ParkingCard.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UParkingCard.parkingStationId)
                        .and(CriteriaBuilder.from(UParkingCard.parkingStationId, "==", parkingStation.getId()))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @GetMapping("/{parkingStationId}/parking-cards/{parkingCardId}/parking-vehicle-registration-1/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration1(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));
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

    @GetMapping("/{parkingStationId}/parking-cards/{parkingCardId}/parking-vehicle-registration-2/file")
    public ResponseEntity<Resource> getParkingVehicleRegistration2(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));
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

    @GetMapping("/{parkingStationId}/parking-cards/{parkingCardId}/parking-vehicle-image/file")
    public ResponseEntity<?> getParkingVehicleImage(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));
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

    @PutMapping("/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<Long>> updateById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateParkingCardRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        Update update = new Update();
        if (body.getType() != null) update.set(UParkingCard.type, body.getType());
        if (body.getCustomerEmail() != null) update.set(UParkingCard.customerEmail, body.getCustomerEmail());
        if (body.getCustomerName() != null) update.set(UParkingCard.customerName, body.getCustomerName());
        if (body.getCustomerAddress() != null) update.set(UParkingCard.customerAddress, body.getCustomerAddress());
        if (body.getCustomerFullName() != null) update.set(UParkingCard.customerFullName, body.getCustomerFullName());
        if (body.getCustomerPhoneNumber() != null) update.set(UParkingCard.customerPhoneNumber, body.getCustomerPhoneNumber());
        if (body.getParkingVehicleType() != null) update.set(UParkingCard.parkingVehicleType, body.getParkingVehicleType());
        if (body.getParkingVehiclePlateNumber() != null) update.set(UParkingCard.parkingVehiclePlateNumber, body.getParkingVehiclePlateNumber());
        if (body.getParkingVehicleBrand() != null) update.set(UParkingCard.parkingVehicleBrand, body.getParkingVehicleBrand());
        if (body.getParkingVehicleColor() != null) update.set(UParkingCard.parkingVehicleColor, body.getParkingVehicleColor());
        if (body.getDescription() != null) update.set(UParkingCard.description, body.getDescription());
        update.set(UParkingCard.updatedAt, System.currentTimeMillis());

        Query q = new Query(CCriteria.idIs(parkingCardObjectId).and(UParkingCard.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId));
        rabbitTemplate.convertAndSend(NS.PARKING_CARD, RoutingKey.UPDATED, parkingCardId);

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/parking-cards/{parkingCardId}/activate")
    public ResponseEntity<BaseResponse<Long>> activate(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ActivateParkingCardRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);
        LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

        Update update = new Update();
        update.set(UParkingCard.startedAt, body.getStartedAt());
        update.set(UParkingCard.registeredMonths, body.getRegisteredMonths());
        update.set(UParkingCard.expiredAt, expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        update.set(UParkingCard.activateStatus, ParkingCardActivateStatus.ACTIVATED);
        update.set(UParkingCard.updatedAt, System.currentTimeMillis());

        Query q = new Query(CCriteria.idIs(parkingCardObjectId).and(UParkingCard.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId));
        rabbitTemplate.convertAndSend(NS.PARKING_CARD, RoutingKey.UPDATED, parkingCardId);

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{parkingStationId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));
        simpleParkingCardRepository.deleteById(parkingCardObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }

    @GetMapping("/{parkingStationId}/parking-cards/{parkingCardId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));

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

    @GetMapping("/{parkingStationId}/parking-cards/{parkingCardId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));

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

    @GetMapping("/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));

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

    @GetMapping("/{parkingStationId}/parking-cards/{parkingCardId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingCards(parkingCardId)));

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
