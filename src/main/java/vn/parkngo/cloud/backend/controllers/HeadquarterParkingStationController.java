package vn.parkngo.cloud.backend.controllers;


import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.gridfs.model.GridFSFile;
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
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api/headquarters")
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

    @PostMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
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

    @PostMapping("/{headquarterId}/parking-station")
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

    @GetMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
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

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}")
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

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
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

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/photo-1/file")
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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/photo-1/file")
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

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/daily-parking-fee")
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

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-fee")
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

    @PutMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<Integer>> updateMany(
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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatus>> getCurrentStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStationCurrentStatus currentStatusResponse = parkingStationService.getCurrentStatusByIdAndHeadquarterId(parkingStationId, headquarterId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-num-vehicles")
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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-num-parking-cards")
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

    @DeleteMapping("/{headquarterId}/parking-stations/{parkingStationId}")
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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions")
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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/image-in/file")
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
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingSessionId));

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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/image-out/file")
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
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingSessionId));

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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-in/file")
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
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingSessionId));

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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-out/file")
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
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingSessionId));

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
}
