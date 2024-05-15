package vn.parkngo.cloud.backend.controllers;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import vn.parkngo.cloud.backend.constants.*;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.*;
import vn.parkngo.cloud.backend.utils.GeoJsonUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import javax.validation.Valid;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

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
            parkingStation.updateRns();
            parkingStation.updateTspDownStreamOpLogUserVehicleCollectionName();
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
        parkingStation.updateRns();
        parkingStation.updateTspDownStreamOpLogUserVehicleCollectionName();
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
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStation> parkingStations = new QueryExecutor<>(mongoTemplate, ParkingStation.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStation.headquarterId)
                .addCriteriaPart(KParkingStation.headquarterId, Operator.EQ, headquarterId)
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

        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));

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

        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));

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

        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));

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

        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));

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
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));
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
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));
        simpleParkingStationRepository.deleteById(parkingStation.getId());
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions")
    public ResponseEntity<BaseResponse<List<ParkingSession>>> findParkingSessions(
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

        List<ParkingSession> parkingSessions = new QueryExecutor<>(mongoTemplate, ParkingSession.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingSession.parkingStationId)
                .addCriteriaPart(KParkingSession.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingSessions));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/image-in/file")
    public ResponseEntity<Resource> getParkingSessionImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getImageInFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/image-out/file")
    public ResponseEntity<Resource> getParkingSessionImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getImageOutFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-in/file")
    public ResponseEntity<Resource> getParkingSessionOverviewImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getOverviewImageInFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-out/file")
    public ResponseEntity<Resource> getParkingSessionOverviewImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getOverviewImageOutFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications")
    public ResponseEntity<BaseResponse<List<ParkingStationNotification>>> findManyNotifications(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationNotification> notifications = new QueryExecutor<>(mongoTemplate, ParkingStationNotification.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationNotification.headquarterId)
                .addDropKey(KParkingStationNotification.parkingStationId)
                .addCriteriaPart(KParkingStationNotification.headquarterId, Operator.EQ, headquarterId)
                .addCriteriaPart(KParkingStationNotification.parkingStationId, Operator.EQ, parkingStationId)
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

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManySimpleAds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateSimpleAdRequest> bodies
    ) throws SafeException {
        List<SimpleAd> simpleAds = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
                }

                SimpleAd ad = new SimpleAd();
                ad.setHeadquarterId(headquarterId);
                ad.setParkingStationId(parkingStationId);
                ad.setTitle(body.getTitle());
                ad.setContent(body.getContent());
                ad.setLink(body.getLink());
                ad.setLinks(body.getLinks());
                ad.setPreviewImageFileId(ObjectIdUtils.force(body.getPreviewImageFileId()));
                ad.setIconFileId(ObjectIdUtils.force(body.getIconFileId()));
                ad.setCreatedAt(System.currentTimeMillis());
                ad.setUpdatedAt(System.currentTimeMillis());
                ad.setStartAt(body.getStartAt());
                ad.setEndAt(body.getEndAt());
                ad.setPlacement(body.getPlacement());
                simpleAds.add(ad);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(simpleAds);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads")
    public ResponseEntity<BaseResponse<List<SimpleAd>>> findSimpleAds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<SimpleAd> simpleAds = new QueryExecutor<>(mongoTemplate, SimpleAd.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KSimpleAd.headquarterId)
                .addDropKey(KSimpleAd.parkingStationId)
                .addCriteriaPart(KSimpleAd.headquarterId, Operator.EQ, headquarterId)
                .addCriteriaPart(KSimpleAd.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<Long>> updateAdById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody UpdateSimpleAdRequest body
    ) throws SafeException {
        Update update = UpdateSimpleAd.builder()
                .titleIfNotNull(body.getTitle())
                .contentIfNotNull(body.getContent())
                .linkIfNotNull(body.getLink())
                .linksIfNotNull(body.getLinks())
                .previewImageFileIdIfNotNull(ObjectIdUtils.force(body.getPreviewImageFileId()))
                .iconFileIdIfNotNull(ObjectIdUtils.force(body.getIconFileId()))
                .startAtIfNotNull(body.getStartAt())
                .endAtIfNotNull(body.getEndAt())
                .placementIfNotNull(body.getPlacement())
                .targetEndUserIfNotNull(body.getTargetEndUser())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KSimpleAd.id).is(simpleAdId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.headquarterId).is(headquarterId)
        ), update, SimpleAd.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> deleteAdById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));

        mongoTemplate.remove(simpleAd);

        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}/preview-image/file")
    public ResponseEntity<Resource> getAdPreviewImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));

        ObjectId fileId = simpleAd.getPreviewImageFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}/icon/file")
    public ResponseEntity<Resource> getAdIcon(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));

        ObjectId fileId = simpleAd.getIconFileId();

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

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-num-vehicle-report")
    public ResponseEntity<BaseResponse<?>> createDailyNumVehicleReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateDailyNumVehicleReportRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationDailyNumVehicleReport report = new ParkingStationDailyNumVehicleReport();
        report.setParkingStationId(parkingStationId);
        report.setDailyNumVehicles(body.getDailyNumVehicles());
        report.setDailyNumPetrolCars(body.getDailyNumPetrolCars());
        report.setDailyNumPetrolMotorbikes(body.getDailyNumPetrolMotorbikes());
        report.setDailyNumElectricCars(body.getDailyNumElectricCars());
        report.setDailyNumElectricMotorbikes(body.getDailyNumElectricMotorbikes());
        report.setCreatedAt(System.currentTimeMillis());
        mongoTemplate.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-num-vehicle-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyNumVehicleReport>>> findDailyNumVehicleReports(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingStationDailyNumVehicleReport> reports = new QueryExecutor<>(mongoTemplate, ParkingStationDailyNumVehicleReport.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationDailyNumVehicleReport.parkingStationId)
                .addCriteriaPart(KParkingStationDailyNumVehicleReport.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-parking-card-usage-report")
    public ResponseEntity<BaseResponse<?>> createDailyCardUserReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateParkingCardUsageReportRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationDailyParkingCardUsageReport report = new ParkingStationDailyParkingCardUsageReport();
        report.setParkingStationId(parkingStationId);
        report.setTotalDailyParkingCardsUsage(body.getTotalDailyParkingCardsUsage());
        report.setTotalMonthlyParkingCardsUsage(body.getTotalMonthlyParkingCardsUsage());
        report.setCreatedAt(System.currentTimeMillis());
        mongoTemplate.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-parking-card-usage-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyParkingCardUsageReport>>> findDailyCardUsageReports(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationDailyParkingCardUsageReport> reports = new QueryExecutor<>(mongoTemplate, ParkingStationDailyParkingCardUsageReport.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationDailyParkingCardUsageReport.parkingStationId)
                .addCriteriaPart(KParkingStationDailyParkingCardUsageReport.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/daily-revenues")
    public ResponseEntity<BaseResponse<List<ParkingStationDailyRevenue>>> findDailyRevenues(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationDailyRevenue> reports = new QueryExecutor<>(mongoTemplate, ParkingStationDailyRevenue.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationDailyRevenue.parkingStationId)
                .addCriteriaPart(KParkingStationDailyRevenue.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-card-usage-report")
    public ResponseEntity<BaseResponse<?>> createMonthlyCardUsageReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateParkingCardUsageReportRequest body
    ) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingStationMonthlyParkingCardUsageReport report = new ParkingStationMonthlyParkingCardUsageReport();
        report.setParkingStationId(parkingStationId);
        report.setTotalDailyParkingCardsUsage(body.getTotalDailyParkingCardsUsage());
        report.setTotalMonthlyParkingCardsUsage(body.getTotalMonthlyParkingCardsUsage());
        report.setCreatedAt(System.currentTimeMillis());

        mongoTemplate.save(report);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-card-usage-reports")
    public ResponseEntity<BaseResponse<List<ParkingStationMonthlyParkingCardUsageReport>>> findMonthlyCardUsageReport(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationMonthlyParkingCardUsageReport> reports = new QueryExecutor<>(mongoTemplate, ParkingStationMonthlyParkingCardUsageReport.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationMonthlyParkingCardUsageReport.parkingStationId)
                .addCriteriaPart(KParkingStationMonthlyParkingCardUsageReport.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/monthly-revenues")
    public ResponseEntity<BaseResponse<List<ParkingStationMonthlyRevenue>>> findMonthlyRevenues(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingStationMonthlyRevenue> reports = new QueryExecutor<>(mongoTemplate, ParkingStationMonthlyRevenue.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStationMonthlyRevenue.parkingStationId)
                .addCriteriaPart(KParkingStationMonthlyRevenue.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/vip-qr-s")
    public ResponseEntity<BaseResponse<List<VIP_QR>>> findVipQrs(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<VIP_QR> vipQrs = new QueryExecutor<>(mongoTemplate, VIP_QR.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KVIP_QR.parkingStationId, KVIP_QR.headquarterId)
                .addCriteriaPart(KVIP_QR.parkingStationId, Operator.EQ, parkingStationId)
                .addCriteriaPart(KVIP_QR.headquarterId, Operator.EQ, headquarterId)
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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> findSoftwareAccounts(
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
        List<SoftwareAccount> softwareAccounts = new QueryExecutor<>(mongoTemplate, SoftwareAccount.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KSoftwareAccount.parkingStationId)
                .addCriteriaPart(KSoftwareAccount.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/{accountId}")
    public ResponseEntity<BaseResponse<SoftwareAccount>> getSoftwareAccountById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        SoftwareAccount softwareAccount = mongoTemplate.findOne(new Query(
                Criteria.where(KSoftwareAccount.id).is(softwareAccountId)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), SoftwareAccount.class);
        if (isNull(softwareAccount)) throw new NotFoundException(NS.builder()
                .headquarters(headquarterId)
                .parkingStations(parkingStationId)
                .softwareAccounts(softwareAccountId));
        return ResponseEntity.ok(BaseResponse.success(softwareAccount));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/{accountId}/api-key/refresh")
    public ResponseEntity<BaseResponse<String>> refreshSofwareAccountApiKey(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KSoftwareAccount.id).is(softwareAccountId)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), UpdateSoftwareAccount.builder().apiKey(UUID.randomUUID().toString()).build(), SoftwareAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder()
                    .headquarters(headquarterId)
                    .parkingStations(parkingStationId)
                    .softwareAccounts(softwareAccountId));
        }
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/{accountId}/api-key/authentication")
    public ResponseEntity<BaseResponse<String>> getSoftwareAccountApiKeyAuthentication(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("accountId") String softwareAccountId
    ) throws SafeException, JsonProcessingException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        SoftwareAccount softwareAccount = mongoTemplate.findOne(new Query(
                Criteria.where(KSoftwareAccount.id).is(softwareAccountId)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), SoftwareAccount.class);
        if (isNull(softwareAccount)) throw new NotFoundException(NS.builder()
                .headquarters(headquarterId)
                .parkingStations(parkingStationId)
                .softwareAccounts(softwareAccountId));
        Principal principal = new Principal();
        principal.setAccountId(softwareAccountId);
        principal.setAccountNameSpace(NS.builder().parkingStations(parkingStationId).softwareAccounts(softwareAccountId).build());
        principal.setApiKey(softwareAccount.getApiKey());
        return ResponseEntity.ok(BaseResponse.success(Principal.join(softwareAccountId, softwareAccount.getApiKey())));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts")
    public ResponseEntity<BaseResponse<List<SoftwareAccount>>> createManySoftwareAccounts(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateSoftwareAccountRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<SoftwareAccount> softwareAccounts = bodies.getData().stream().map(body -> {
            SoftwareAccount account = new SoftwareAccount();
            account.updateRns();
            account.setUsername(body.getUsername());
            account.setPassword(PasswordUtils.hash(body.getPassword()));
            account.setParkingStationId(parkingStation.getId());
            account.setHeadquarterId(parkingStation.getHeadquarterId());
            account.setApiKey(UUID.randomUUID().toString());
            account.setCreatedAt(System.currentTimeMillis());
            account.setUpdatedAt(System.currentTimeMillis());
            return account;
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(softwareAccounts);
        return ResponseEntity.ok(BaseResponse.success(softwareAccounts));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/software-accounts/ids")
    public ResponseEntity<BaseResponse<Long>> deleteManySoftwareAccountsByIds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        List<SoftwareAccount> toBeDeleted = new LinkedList<>();
        DeleteResult deleteResult = mongoTemplate.remove(new Query(
                Criteria.where(KSoftwareAccount.id).in(ids)
                        .and(KSoftwareAccount.parkingStationId).is(parkingStationId)
                        .and(KSoftwareAccount.headquarterId).is(headquarterId)
        ), SoftwareAccount.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> findParkingGates(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<ParkingGate> parkingGates = mongoTemplate.find(new Query(Criteria.where(KParkingGate.parkingStationId).is(parkingStationId)), ParkingGate.class);
        return ResponseEntity.ok(BaseResponse.success(parkingGates));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<ParkingGate>> getById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingGate parkingGate = mongoTemplate.findOne(new Query(Criteria.where(KParkingGate.id).is(parkingGateId).and(KParkingGate.parkingStationId).is(parkingStationId)), ParkingGate.class);
        if (isNull(parkingGate)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingGates(parkingGateId));
        return ResponseEntity.ok(BaseResponse.success(parkingGate));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> createManyParkingGates(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingGateRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        List<ParkingGate> parkingGates = bodies.getData().stream().map(body -> {
            ParkingGate gate = new ParkingGate();

            gate.setName(body.getName());
            gate.setParkingStationId(parkingStation.getId());
            gate.setParkingAreaId(body.getParkingAreaId());
            gate.setLat(body.getLat());
            gate.setLng(body.getLng());
            gate.setX(body.getX());
            gate.setY(body.getY());
            gate.setZ(body.getZ());

            gate.setCreatedAt(System.currentTimeMillis());
            return gate;
        }).collect(Collectors.toList());

        mongoTemplate.insertAll(parkingGates);
        return ResponseEntity.ok(BaseResponse.success(parkingGates));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gate")
    public ResponseEntity<BaseResponse<ParkingGate>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingGateRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        ParkingGate gate = new ParkingGate();

        gate.setName(body.getName());
        gate.setParkingStationId(parkingStation.getId());
        gate.setParkingAreaId(body.getParkingAreaId());
        gate.setLat(body.getLat());
        gate.setLng(body.getLng());
        gate.setX(body.getX());
        gate.setY(body.getY());
        gate.setZ(body.getZ());

        gate.setCreatedAt(System.currentTimeMillis());

        mongoTemplate.insert(gate);
        return ResponseEntity.ok(BaseResponse.success(gate));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<Integer>> updateManyParkingGates(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingGateRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingGate.class);
        for (UpdateParkingGateRequest body : bodies.getData()) {
            String parkingGateId = body.getId();
            Update update = UpdateParkingGate.builder()
                    .nameIfNotNull(body.getName())
                    .parkingAreaIdIfNotNull(body.getParkingAreaId())
                    .latIfNotNull(body.getLat())
                    .lngIfNotNull(body.getLng())
                    .xIfNotNull(body.getX())
                    .yIfNotNull(body.getY())
                    .zIfNotNull(body.getZ())
                    .build();
            bulkOps.updateOne(new Query(
                    Criteria.where(KParkingGate.id).is(parkingGateId).and(KParkingGate.parkingStationId).is(parkingStationId)
            ), update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody UpdateParkingGateRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        Update update = UpdateParkingGate.builder()
                .nameIfNotNull(body.getName())
                .parkingAreaIdIfNotNull(body.getParkingAreaId())
                .latIfNotNull(body.getLat())
                .lngIfNotNull(body.getLng())
                .xIfNotNull(body.getX())
                .yIfNotNull(body.getY())
                .zIfNotNull(body.getZ())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingGate.id).is(parkingGateId).and(KParkingGate.parkingStationId).is(parkingStationId)
        ), update, ParkingGate.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingGates(parkingGateId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/ids")
    public ResponseEntity<BaseResponse<Long>> deleteByIds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        DeleteResult deleteResult = mongoTemplate.remove(new Query(
                Criteria.where(KParkingGate.id).in(ids).and(KParkingGate.parkingStationId).is(parkingStationId)
        ), ParkingGate.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<TspParkingStationDevice> devices = mongoTemplate.find(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId).and(KTspParkingStationDevice.parking_gate_id).is(parkingGateId)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createManyDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<TspParkingStationDevice> devices = bodies.getData()
                .stream()
                .map(x -> {
                    TspParkingStationDevice device = new TspParkingStationDevice();
                    device.setName(x.getName());
                    device.setIp(x.getIp());
                    device.setPort(x.getPort());
                    device.setRtsp_url(x.getRtsp_url());
                    device.setImage_url(x.getImage_url());
                    device.setParking_station_id(parkingStationId);
                    device.setParking_gate_id(parkingGateId);
                    return device;
                })
                .collect(Collectors.toList());

        mongoTemplate.insertAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findTspDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<TspParkingStationDevice> devices = new QueryExecutor<>(mongoTemplate, TspParkingStationDevice.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KTspParkingStationDevice.parking_station_id)
                .addCriteriaPart(KTspParkingStationDevice.parking_station_id, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createManyTspDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<TspParkingStationDevice> devices = bodies.getData().stream().map(body -> {
            TspParkingStationDevice device = new TspParkingStationDevice();
            device.setId(body.getId());
            device.setName(body.getName());
            device.setIp(body.getIp());
            device.setPort(body.getPort());
            device.setRtsp_url(body.getRtsp_url());
            device.setImage_url(body.getImage_url());
            device.setParking_station_id(parkingStationId);
            device.setDescribe(body.getDescribe());
            return device;
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices")
    public ResponseEntity<BaseResponse<Integer>> updateManyTspDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, TspParkingStationDevice.class);
        for (UpdateTspParkingStationDeviceRequest body : bodies.getData()) {
            String deviceId = body.getId();
            Update update = UpdateTspParkingStationDevice.builder()
                    .rtsp_urlIfNotNull(body.getRtsp_url())
                    .parking_area_idIfNotNull(body.getParking_area_id())
                    .parking_gate_idIfNotNull(body.getParking_gate_id())
                    .ipIfNotNull(body.getIp())
                    .portIfNotNull(body.getPort())
                    .image_urlIfNotNull(body.getImage_url())
                    .nameIfNotNull(body.getName())
                    .describeIfNotNull(body.getDescribe())
                    .build();
            bulkOps.updateOne(new Query(
                    Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId)
            ), update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/status")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody StringStatusRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Query q = new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateTspParkingStationDevice.builder().status(body.getStatus()).build(), TspParkingStationDevice.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/parking-area-id")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceParkingAreaId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody IdRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Query q = new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateTspParkingStationDevice.builder().parking_area_id(body.getId()).build(), TspParkingStationDevice.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/parking-gate-id")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceParkingGateId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody IdRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Query q = new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateTspParkingStationDevice.builder().parking_gate_id(body.getId()).build(), TspParkingStationDevice.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/image/file")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceImageFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        if (file == null) {
            throw new NoFileUploadException("file");
        }
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        TspParkingStationDevice device = mongoTemplate.findOne(new Query(
                Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId)
        ), TspParkingStationDevice.class);
        if (isNull(device)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));

        String filename = NS.builder().tspParkingDevices(deviceId).build() + "/image";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(device.getImage_file_id());
        mongoTemplate.updateFirst(new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId)),
                UpdateTspParkingStationDevice.builder().image_file_id(fileId).build(),
                TspParkingStationDevice.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/ids")
    public ResponseEntity<BaseResponse<?>> deleteTspDevicesByIds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        mongoTemplate.remove(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId)
                        .and(KTspParkingStationDevice.id).in(ids)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-licenses")
    public ResponseEntity<BaseResponse<List<TspLicense>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateTspLicenseRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<TspLicense> tspLicenses = bodies.getData().stream().map(body -> {
            TspLicense l = new TspLicense();
            l.setId(UUID.randomUUID().toString());
            l.setAlgorithm("HS256");
            l.setParking_station_id(parkingStationId);
            l.setHeadquarter_id(parkingStation.getHeadquarterId());
            l.setDuration_months(body.getDuration_months());
            l.setCompany_name(body.getCompany_name());
            l.setType(body.getType());
            l.setPhone_number(body.getPhone_number());
            l.setCustomer(body.getCustomer());
            l.setMac_address(body.getMac_address());
            l.setComputer_name(body.getComputer_name());
            l.setSecret(body.getSecret());
            return l;
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(tspLicenses);
        return ResponseEntity.ok(BaseResponse.success(tspLicenses));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-licenses")
    public ResponseEntity<BaseResponse<List<TspLicense>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<TspLicense> tspLicenses = new QueryExecutor<>(mongoTemplate, TspLicense.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KTspLicense.parking_station_id, KTspLicense.headquarter_id)
                .addCriteriaPart(KTspLicense.parking_station_id, Operator.EQ, parkingStationId)
                .addCriteriaPart(KTspLicense.headquarter_id, Operator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(tspLicenses));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-licenses/{tspLicenseId}/activate")
    public ResponseEntity<BaseResponse<ActivateTspLicenseResponse>> activate(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("tspLicenseId") String tspLicenseId,
            @Valid @RequestBody ActivateTspLicenseRequest body
    ) throws SafeException, JsonProcessingException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        TspLicense tspLicense = mongoTemplate.findOne(new Query(
                Criteria.where(KTspLicense.parking_station_id).is(parkingStationId).and(KTspLicense.id).is(tspLicenseId)
        ), TspLicense.class);
        if (isNull(tspLicense)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspLicenses(tspLicenseId));
        if (tspLicense.getToken() != null && !tspLicense.getToken().isEmpty()) {
            throw new TspLicenseActivatedException(NS.builder().parkingStations(parkingStationId).tspLicenses(tspLicenseId).build());
        }

        LocalDate startedAt = LocalDate.now();
        LocalDate expiredAt = startedAt.plusMonths(tspLicense.getDuration_months());
        tspLicense.setStarted_at(startedAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        tspLicense.setExpired_at(expiredAt.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        tspLicense.setStartedAt(startedAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        tspLicense.setExpiredAt(expiredAt.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        if (body.getComputer_name() != null) tspLicense.setComputer_name(body.getComputer_name());
        if (body.getCompany_name() != null) tspLicense.setCompany_name(body.getCompany_name());
        if (body.getCustomer() != null) tspLicense.setCustomer(body.getCustomer());
        if (body.getMac_address() != null) tspLicense.setMac_address(body.getMac_address());
        if (body.getPhone_number() != null) tspLicense.setPhone_number(body.getPhone_number());
        if (body.getType() != null) tspLicense.setType(body.getType());
        String token = TspLicenseService.activate(tspLicense);
        tspLicense.setToken(token);
        mongoTemplate.save(tspLicense);

        ActivateTspLicenseResponse response = new ActivateTspLicenseResponse();
        response.setToken(token);
        response.setSecret(tspLicense.getSecret());
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-licenses/{tspLicenseId}/re-activate")
    public ResponseEntity<BaseResponse<ActivateTspLicenseResponse>> reActivate(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("tspLicenseId") String tspLicenseId,
            @Valid @RequestBody ActivateTspLicenseRequest body
    ) throws SafeException, JsonProcessingException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        TspLicense tspLicense = mongoTemplate.findOne(new Query(
                Criteria.where(KTspLicense.parking_station_id).is(parkingStationId).and(KTspLicense.id).is(tspLicenseId)
        ), TspLicense.class);
        if (isNull(tspLicense)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspLicenses(tspLicenseId));

        LocalDate startedAt = LocalDate.now();
        LocalDate expiredAt = startedAt.plusMonths(tspLicense.getDuration_months());
        tspLicense.setStarted_at(startedAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        tspLicense.setExpired_at(expiredAt.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        tspLicense.setStartedAt(startedAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        tspLicense.setExpiredAt(expiredAt.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        if (body.getComputer_name() != null) tspLicense.setComputer_name(body.getComputer_name());
        if (body.getCompany_name() != null) tspLicense.setCompany_name(body.getCompany_name());
        if (body.getCustomer() != null) tspLicense.setCustomer(body.getCustomer());
        if (body.getMac_address() != null) tspLicense.setMac_address(body.getMac_address());
        if (body.getPhone_number() != null) tspLicense.setPhone_number(body.getPhone_number());
        if (body.getType() != null) tspLicense.setType(body.getType());
        String token = TspLicenseService.activate(tspLicense);
        tspLicense.setToken(token);
        mongoTemplate.save(tspLicense);

        ActivateTspLicenseResponse response = new ActivateTspLicenseResponse();
        response.setToken(token);
        response.setSecret(tspLicense.getSecret());
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-licenses/{tspLicenseId}/token")
    public ResponseEntity<BaseResponse<String>> getToken(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("tspLicenseId") String tspLicenseId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        TspLicense tspLicense = mongoTemplate.findOne(new Query(
                Criteria.where(KTspLicense.parking_station_id).is(parkingStationId).and(KTspLicense.id).is(tspLicenseId)
        ), TspLicense.class);
        if (isNull(tspLicense)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspLicenses(tspLicenseId));
        String token = tspLicense.getToken();
        return ResponseEntity.ok(BaseResponse.success(token));
    }
}
