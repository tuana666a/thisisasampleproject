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
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDeviceStatusRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.Q;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private SimpleParkingStationCurrentNumVehiclesRepository simpleParkingStationCurrentNumVehiclesRepository;

    @Autowired
    private SimpleParkingStationCurrentNumParkingCardsRepository simpleParkingStationCurrentNumParkingCardsRepository;

    @Autowired
    private SimpleParkingStationDeviceStatusRepository simpleParkingStationDeviceStatusRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;
    private @Autowired ParkingStationService parkingStationService;

    @PostMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateParkingStationRequest2> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        List<ParkingStation> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            ParkingStation parkingStation = new ParkingStation();
            parkingStation.setCode(UUID.randomUUID().toString());

            parkingStation.setName(body.getName());

            parkingStation.setParkingStationImageUrl(body.getParkingStationImageUrl());
            parkingStation.setMapUrl(body.getMapUrl());
            parkingStation.setAddress(body.getAddress());

            parkingStation.setMaxNumVehicles(body.getMaxNumVehicles());
            parkingStation.setMaxNumPetrolCars(body.getMaxNumPetrolCars());
            parkingStation.setMaxNumElectricCars(body.getMaxNumElectricCars());
            parkingStation.setMaxNumPetrolMotorbikes(body.getMaxNumPetrolMotorbikes());
            parkingStation.setMaxNumElectricMotorbikes(body.getMaxNumElectricMotorbikes());
            parkingStation.setMaxNumBikes(body.getMaxNumBikes());

            parkingStation.setMaxNumMonthlyParkingCards(body.getMaxNumMonthlyParkingCards());
            parkingStation.setMaxNumDailyParkingCards(body.getMaxNumDailyParkingCards());

            if (body.getLatitude() != null) parkingStation.setLatitude(body.getLatitude());
            if (body.getLongitude() != null) parkingStation.setLongitude(body.getLongitude());

            parkingStation.setParkingFeeUnit(FeeUnit.VND);

            parkingStation.setSupportElectricBikeCharge(body.getSupportElectricBikeCharge());
            parkingStation.setSupportElectricMotorbikeCharge(body.getSupportElectricMotorbikeCharge());
            parkingStation.setSupportElectricCarCharge(body.getSupportElectricCarCharge());

            parkingStation.setHeadquarterId(headquarterObjectId);
            parkingStation.setOpenTime(body.getOpenTime());
            parkingStation.setClosedTime(body.getClosedTime());

            parkingStation.setCreatedAt(System.currentTimeMillis());
            toBeInserted.add(parkingStation);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        simpleParkingStationRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/{headquarterId}/parking-station")
    public ResponseEntity<BaseResponse<ParkingStation>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateParkingStationRequest2 body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        ParkingStation parkingStation = new ParkingStation();
        parkingStation.setCode(UUID.randomUUID().toString());

        parkingStation.setName(body.getName());

        parkingStation.setParkingStationImageUrl(body.getParkingStationImageUrl());
        parkingStation.setMapUrl(body.getMapUrl());
        parkingStation.setAddress(body.getAddress());

        parkingStation.setMaxNumVehicles(body.getMaxNumVehicles());
        parkingStation.setMaxNumPetrolCars(body.getMaxNumPetrolCars());
        parkingStation.setMaxNumElectricCars(body.getMaxNumElectricCars());
        parkingStation.setMaxNumPetrolMotorbikes(body.getMaxNumPetrolMotorbikes());
        parkingStation.setMaxNumElectricMotorbikes(body.getMaxNumElectricMotorbikes());
        parkingStation.setMaxNumBikes(body.getMaxNumBikes());

        parkingStation.setMaxNumMonthlyParkingCards(body.getMaxNumMonthlyParkingCards());
        parkingStation.setMaxNumDailyParkingCards(body.getMaxNumDailyParkingCards());

        if (body.getLatitude() != null) parkingStation.setLatitude(body.getLatitude());
        if (body.getLongitude() != null) parkingStation.setLongitude(body.getLongitude());

        parkingStation.setParkingFeeUnit(FeeUnit.VND);

        parkingStation.setSupportElectricBikeCharge(body.getSupportElectricBikeCharge());
        parkingStation.setSupportElectricMotorbikeCharge(body.getSupportElectricMotorbikeCharge());
        parkingStation.setSupportElectricCarCharge(body.getSupportElectricCarCharge());

        parkingStation.setHeadquarterId(headquarterObjectId);
        parkingStation.setOpenTime(body.getOpenTime());
        parkingStation.setClosedTime(body.getClosedTime());

        parkingStation.setCreatedAt(System.currentTimeMillis());

        ParkingStation saved = simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @GetMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        List<ParkingStation> parkingStations = new QueryExecutor<>(ParkingStation.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UpdateParkingStation.headquarterId)
                        .and(CriteriaBuilder.from(UpdateParkingStation.headquarterId, "==", headquarterObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationRequest2 body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStation.nameIfNotNull(update, body.getName());
        UpdateParkingStation.addressIfNotNull(update, body.getAddress());
        UpdateParkingStation.mapUrlIfNotNull(update, body.getMapUrl());
        UpdateParkingStation.parkingStationImageUrlIfNotNull(update, body.getParkingStationImageUrl());
        UpdateParkingStation.maxNumPetrolCarsIfNotNull(update, body.getMaxNumPetrolCars());
        UpdateParkingStation.maxNumPetrolMotorbikesIfNotNull(update, body.getMaxNumPetrolMotorbikes());
        UpdateParkingStation.maxNumMonthlyParkingCardsIfNotNull(update, body.getMaxNumMonthlyParkingCards());
        UpdateParkingStation.maxNumDailyParkingCardsIfNotNull(update, body.getMaxNumDailyParkingCards());
        UpdateParkingStation.openTimeIfNotNull(update, body.getOpenTime());
        UpdateParkingStation.closedTimeIfNotNull(update, body.getClosedTime());
        UpdateParkingStation.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(parkingStationObjectId).and(UpdateParkingStation.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
    public ResponseEntity<BaseResponse<Void>> updateAvatarImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        String fileName = NS.create().parkingStations(parkingStationId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingStation.getAvatarFileId());
        mongoTemplate.updateFirst(Q.id(parkingStationObjectId), UpdateParkingStation.avatarFileId(fileId), ParkingStation.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
    public ResponseEntity<Resource> getAvatarImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        ObjectId fileId = parkingStation.getAvatarFileId();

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

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/photo-1/file")
    public ResponseEntity<BaseResponse<Void>> updatePhoto1Image(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        Authentication token = SecurityContextUtils.getAuthentication();

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        String fileName = NS.create().parkingStations(parkingStationId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingStation.getPhoto1FileId());
        mongoTemplate.updateFirst(Q.id(parkingStationObjectId), UpdateParkingStation.photo1FileId(fileId), ParkingStation.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/photo-1/file")
    public ResponseEntity<Resource> getPhoto1Image(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        ObjectId fileId = parkingStation.getPhoto1FileId();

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

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/daily-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateDailyParkingStationParkingFee(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStation.dailyParkingFeeIfNotNull(update, body.getDailyParkingFee());
        UpdateParkingStation.dailyPetrolCarParkingFeeIfNotNull(update, body.getDailyPetrolCarParkingFee());
        UpdateParkingStation.dailyPetrolMotorbikeParkingFeeIfNotNull(update, body.getDailyPetrolMotorbikeParkingFee());
        UpdateParkingStation.dailyElectricCarParkingFeeIfNotNull(update, body.getDailyElectricCarParkingFee());
        UpdateParkingStation.dailyElectricMotorbikeParkingFeeIfNotNull(update, body.getDailyElectricMotorbikeParkingFee());
        UpdateParkingStation.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(parkingStationObjectId).and(UpdateParkingStation.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateMonthlyParkingStationParkingFee(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStation.monthlyParkingFee(update, body.getMonthlyParkingFee());
        UpdateParkingStation.monthlyPetrolCarParkingFee(update, body.getMonthlyPetrolCarParkingFee());
        UpdateParkingStation.monthlyPetrolMotorbikeParkingFee(update, body.getMonthlyPetrolMotorbikeParkingFee());
        UpdateParkingStation.monthlyElectricCarParkingFee(update, body.getMonthlyElectricCarParkingFee());
        UpdateParkingStation.monthlyElectricMotorbikeParkingFee(update, body.getMonthlyElectricMotorbikeParkingFee());
        UpdateParkingStation.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(parkingStationObjectId).and(UpdateParkingStation.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<Integer>> updateMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<UpdateParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingStation.class);
        for (UpdateParkingStationRequest body : bodies.getData()) {
            String parkingStationId = body.getId();
            ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
            Update update = new Update();
            UpdateParkingStation.addressIfNotNull(update, body.getAddress());
            UpdateParkingStation.nameIfNotNull(update, body.getName());
            UpdateParkingStation.updatedAt(update, System.currentTimeMillis());
            Query q = new Query(C.id(parkingStationObjectId).and(UpdateParkingStation.headquarterId).is(headquarterObjectId));
            bulkOps.updateOne(q, update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatusResponse>> getCurrentStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStationCurrentStatusResponse currentStatusResponse = parkingStationService.getCurrentStatusByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumVehicles>> getCurrentNumVehicles(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository
                .findOne(QParkingStation.parkingStation.id.eq(parkingStationObjectId)
                        .and(QParkingStation.parkingStation.headquarterId.eq(headquarterObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));
        ParkingStationCurrentNumVehicles currentNumVehicles = simpleParkingStationCurrentNumVehiclesRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumVehicles(parkingStationObjectId));
        return ResponseEntity.ok(BaseResponse.success(currentNumVehicles));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-num-parking-cards")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumParkingCards>> getCurrentNumParkingCards(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository
                .findOne(QParkingStation.parkingStation.id.eq(parkingStationObjectId)
                        .and(QParkingStation.parkingStation.headquarterId.eq(headquarterObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository
                .findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumParkingCards(parkingStationObjectId));

        return ResponseEntity.ok(BaseResponse.success(currentNumParkingCards));
    }

    @DeleteMapping("/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));
        simpleParkingStationRepository.deleteById(parkingStation.getId());
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }
}
