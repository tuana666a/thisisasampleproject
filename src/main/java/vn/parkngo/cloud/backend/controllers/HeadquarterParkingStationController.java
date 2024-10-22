package vn.parkngo.cloud.backend.controllers;


import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.mongo.qrisolver.configs.SupportedOperator;
import jakarta.validation.Valid;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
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
import vn.parkngo.cloud.backend.constants.VIP_QRUsingStatus;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.*;
import vn.parkngo.cloud.backend.utils.GeoJsonUtils;
import vn.parkngo.cloud.backend.utils.ResourceNamespaceUtils;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;
    private @Autowired ParkingStationService parkingStationService;
    private @Autowired AuthService authService;
    private @Autowired SettingService settingService;

    @PostMapping("/headquarters/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyParkingStations(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateParkingStationRequest2> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        List<ParkingStation> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            ParkingStation parkingStation = new ParkingStation();
            parkingStation.setRns(ResourceNamespaceUtils.generateParkingStationNS(parkingStation.getId()));
            parkingStation.setTspDownStreamOpLogUserVehicleCollectionName(ResourceNamespaceUtils.generateParkingStationTspDownStreamOpLogUserVehicleCollectionName(parkingStation.getId()));
            parkingStation.setTspUpstreamSystemLogCollectionName(ResourceNamespaceUtils.generateParkingStationTspUpstreamSystemLogCollectionName(parkingStation.getId()));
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

            parkingStation.setHeadquarterId(headquarterId);
            parkingStation.setOpenTime(body.getOpenTime());
            parkingStation.setClosedTime(body.getClosedTime());

            parkingStation.setCreatedAt(System.currentTimeMillis());
            toBeInserted.add(parkingStation);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        simpleParkingStationRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-station")
    public ResponseEntity<BaseResponse<ParkingStation>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateParkingStationRequest2 body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = new ParkingStation();
        parkingStation.setRns(ResourceNamespaceUtils.generateParkingStationNS(parkingStation.getId()));
        parkingStation.setTspDownStreamOpLogUserVehicleCollectionName(ResourceNamespaceUtils.generateParkingStationTspDownStreamOpLogUserVehicleCollectionName(parkingStation.getId()));
        parkingStation.setTspUpstreamSystemLogCollectionName(ResourceNamespaceUtils.generateParkingStationTspUpstreamSystemLogCollectionName(parkingStation.getId()));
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

        parkingStation.setHeadquarterId(headquarterId);
        parkingStation.setOpenTime(body.getOpenTime());
        parkingStation.setClosedTime(body.getClosedTime());

        parkingStation.setCreatedAt(System.currentTimeMillis());

        ParkingStation saved = simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> findParkingStations(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        List<ParkingStation> parkingStations = new QueryExecutor<>(mongoTemplate, ParkingStation.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStation.headquarterId)
                .addQuery(KParkingStation.headquarterId, SupportedOperator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationRequest2 body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        Update update = UpdateParkingStation.builder()
                .nameIfNotNull(body.getName())
                .addressIfNotNull(body.getAddress())
                .mapUrlIfNotNull(body.getMapUrl())
                .parkingStationImageUrlIfNotNull(body.getParkingStationImageUrl())
                .maxNumPetrolCarsIfNotNull(body.getMaxNumPetrolCars())
                .maxNumPetrolMotorbikesIfNotNull(body.getMaxNumPetrolMotorbikes())
                .maxNumMonthlyParkingCardsIfNotNull(body.getMaxNumMonthlyParkingCards())
                .maxNumDailyParkingCardsIfNotNull(body.getMaxNumDailyParkingCards())
                .openTimeIfNotNull(body.getOpenTime())
                .closedTimeIfNotNull(body.getClosedTime())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
    public ResponseEntity<BaseResponse<Void>> updateAvatarImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        String fileName = NS.builder().parkingStations(parkingStationId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingStation.getAvatarFileId());
        mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), UpdateParkingStation.builder().avatarFileId(fileId).build(), ParkingStation.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
    public ResponseEntity<Resource> getAvatarImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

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

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/photo-1/file")
    public ResponseEntity<BaseResponse<Void>> updatePhoto1Image(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        String fileName = NS.builder().parkingStations(parkingStationId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingStation.getPhoto1FileId());
        mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), UpdateParkingStation.builder().photo1FileId(fileId).build(), ParkingStation.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/photo-1/file")
    public ResponseEntity<Resource> getPhoto1Image(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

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

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateDailyParkingStationParkingFee(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        Update update = UpdateParkingStation.builder()
                .dailyParkingFeeIfNotNull(body.getDailyParkingFee())
                .dailyPetrolCarParkingFeeIfNotNull(body.getDailyPetrolCarParkingFee())
                .dailyPetrolMotorbikeParkingFeeIfNotNull(body.getDailyPetrolMotorbikeParkingFee())
                .dailyElectricCarParkingFeeIfNotNull(body.getDailyElectricCarParkingFee())
                .dailyElectricMotorbikeParkingFeeIfNotNull(body.getDailyElectricMotorbikeParkingFee())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-fee-message")
    public ResponseEntity<BaseResponse<Long>> updateParkingFeeMessage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody StringValueRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        Update update = UpdateParkingStation.builder().parkingFeeMessage(body.getValue()).build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateMonthlyParkingStationParkingFee(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        Update update = UpdateParkingStation.builder()
                .monthlyParkingFee(body.getMonthlyParkingFee())
                .monthlyPetrolCarParkingFee(body.getMonthlyPetrolCarParkingFee())
                .monthlyPetrolMotorbikeParkingFee(body.getMonthlyPetrolMotorbikeParkingFee())
                .monthlyElectricCarParkingFee(body.getMonthlyElectricCarParkingFee())
                .monthlyElectricMotorbikeParkingFee(body.getMonthlyElectricMotorbikeParkingFee())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<Integer>> updateManyParkingStations(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<UpdateParkingStationRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingStation.class);
        for (UpdateParkingStationRequest body : bodies.getData()) {
            String parkingStationId = body.getId();

            Update update = UpdateParkingStation.builder()
                    .addressIfNotNull(body.getAddress())
                    .nameIfNotNull(body.getName())
                    .updatedAt(System.currentTimeMillis())
                    .build();
            bulkOps.updateOne(new Query(
                    Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
            ), update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatus>> getCurrentStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStationCurrentStatus currentStatusResponse = parkingStationService.getCurrentStatusByIdAndHeadquarterId(parkingStationId, headquarterId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumVehicles>> getCurrentNumVehicles(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationCurrentNumVehicles currentNumVehicles = new ParkingStationCurrentNumVehicles();
        BeanUtils.copyProperties(parkingStation, currentNumVehicles);
        return ResponseEntity.ok(BaseResponse.success(currentNumVehicles));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        Update update = UpdateParkingStation.builder()
                .currentNumVehiclesIfNotNull(body.getCurrentNumVehicles())
                .currentNumPetrolCarsIfNotNull(body.getCurrentNumPetrolCars())
                .currentNumPetrolMotorbikesIfNotNull(body.getCurrentNumPetrolMotorbikes())
                .currentNumElectricCarsIfNotNull(body.getCurrentNumElectricCars())
                .currentNumElectricMotorbikesIfNotNull(body.getCurrentNumElectricMotorbikes())
                .currentNumBikesIfNotNull(body.getCurrentNumBikes())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/current-num-parking-cards")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumParkingCards>> getCurrentNumParkingCards(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationCurrentNumParkingCards currentNumParkingCards = new ParkingStationCurrentNumParkingCards();
        BeanUtils.copyProperties(parkingStation, currentNumParkingCards);
        return ResponseEntity.ok(BaseResponse.success(currentNumParkingCards));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        simpleParkingStationRepository.deleteById(parkingStation.getId());
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications")
    public ResponseEntity<BaseResponse<List<ParkingStationNotification>>> findManyNotifications(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {

        List<ParkingStationNotification> notifications = new QueryExecutor<>(mongoTemplate, ParkingStationNotification.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationNotification.headquarterId)
                .addDropKey(KParkingStationNotification.parkingStationId)
                .addQuery(KParkingStationNotification.headquarterId, SupportedOperator.EQ, headquarterId)
                .addQuery(KParkingStationNotification.parkingStationId, SupportedOperator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(notifications));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications/{notificationId}")
    public ResponseEntity<BaseResponse<ParkingStationNotification>> deleteNotificationById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        ParkingStationNotification notification = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStationNotification.headquarterId).is(headquarterId)
                        .and(KParkingStationNotification.parkingStationId).is(parkingStationId)
                        .and(KParkingStationNotification.id).is(notificationId)
        ), ParkingStationNotification.class);
        if (isNull(notification)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).notifications(notificationId));

        mongoTemplate.remove(notification.getId());

        return ResponseEntity.ok(BaseResponse.success(notification));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/vip-qr-s")
    public ResponseEntity<BaseResponse<List<VIP_QR>>> findVipQrs(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        List<VIP_QR> vipQrs = new QueryExecutor<>(mongoTemplate, VIP_QR.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KVIP_QR.parkingStationId, KVIP_QR.headquarterId)
                .addQuery(KVIP_QR.parkingStationId, SupportedOperator.EQ, parkingStationId)
                .addQuery(KVIP_QR.headquarterId, SupportedOperator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(vipQrs));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/vip-qr")
    public ResponseEntity<BaseResponse<VIP_QR>> createOneVipQr(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateVipQrRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        String vipQrBaseUrl = settingService.get("vipQrBaseUrl");
        VIP_QR vipQr = new VIP_QR();
        String code = vipQr.getId();
        vipQr.setParkingStationId(parkingStationId);
        vipQr.setHeadquarterId(parkingStation.getHeadquarterId());

        vipQr.setGuestAddress(body.getGuestAddress());
        vipQr.setGuestCompanyAddress(body.getGuestCompanyAddress());
        vipQr.setGuestCompanyName(body.getGuestCompanyName());
        vipQr.setGuestFullName(body.getGuestFullName());
        vipQr.setGuestName(body.getGuestName());
        vipQr.setGuestEmail(body.getGuestEmail());
        vipQr.setGuestPhoneNumber(body.getGuestPhoneNumber());

        vipQr.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
        vipQr.setParkingVehicleType(body.getParkingVehicleType());
        vipQr.setParkingVehicleBrand(body.getParkingVehicleBrand());
        vipQr.setParkingVehicleColor(body.getParkingVehicleColor());

        vipQr.setUsingStatus(VIP_QRUsingStatus.NOT_USED);
        vipQr.setCode(code);
        vipQr.setContent(vipQrBaseUrl + code);
        vipQr.setCreatedAt(System.currentTimeMillis());

        vipQr.setStartAt(body.getStartAt());
        vipQr.setEndAt(body.getEndAt());
        vipQr.setIsDoubleCheck(body.getIsDoubleCheck());
        VIP_QR saved = mongoTemplate.save(vipQr);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/vip-qr-s/{vipQrId}")
    public ResponseEntity<BaseResponse<VIP_QR>> deleteOneVipQr(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("vipQrId") String vipQrId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        VIP_QR vipQr = mongoTemplate.findOne(new Query(
                Criteria.where(KVIP_QR.parkingStationId).is(parkingStationId)
                        .and(KVIP_QR.headquarterId).is(headquarterId)
                        .and(KVIP_QR.id).is(vipQrId)
        ), VIP_QR.class);
        if (isNull(vipQr)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).vipQrs(vipQrId));
        mongoTemplate.remove(vipQr);
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/geo-location")
    public ResponseEntity<BaseResponse<GeoJsonPoint>> updateParkingStationGeoLocation(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationGeoLocationRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        double lat = body.getLat();
        double lng = body.getLng();
        GeoJsonPoint geoLocation = GeoJsonUtils.createPoint(lat, lng);

        Update update = UpdateParkingStation.builder()
                .latitude(lat)
                .longitude(lng)
                .geoLocation(geoLocation)
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(geoLocation));
    }
}
