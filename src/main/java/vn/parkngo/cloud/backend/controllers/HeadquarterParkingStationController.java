package vn.parkngo.cloud.backend.controllers;


import com.mongodb.client.gridfs.model.GridFSFile;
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
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDeviceStatusRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaRequest;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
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
    private IAutoMapper autoMapper;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @PostMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateParkingStationRequest2> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);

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

            parkingStation.setSupportElectricBikeCharge(body.isSupportElectricBikeCharge());
            parkingStation.setSupportElectricMotorbikeCharge(body.isSupportElectricMotorbikeCharge());
            parkingStation.setSupportElectricCarCharge(body.isSupportElectricCarCharge());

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
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateParkingStationRequest2 body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);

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

        parkingStation.setSupportElectricBikeCharge(body.isSupportElectricBikeCharge());
        parkingStation.setSupportElectricMotorbikeCharge(body.isSupportElectricMotorbikeCharge());
        parkingStation.setSupportElectricCarCharge(body.isSupportElectricCarCharge());

        parkingStation.setHeadquarterId(headquarterObjectId);
        parkingStation.setOpenTime(body.getOpenTime());
        parkingStation.setClosedTime(body.getClosedTime());

        parkingStation.setCreatedAt(System.currentTimeMillis());

        ParkingStation saved = simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @GetMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);

        List<ParkingStation> parkingStations = new QueryExecutor<>(ParkingStation.class)
                .queries(queries)
                .dropKey("headquarterId")
                .and(CriteriaRequest.from("headquarterId", "==", headquarterObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> updateOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationRequest2 body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        parkingStation.setUpdatedAt(System.currentTimeMillis());
        if (body.getName() != null) parkingStation.setName(body.getName());
        if (body.getAddress() != null) parkingStation.setAddress(body.getAddress());
        if (body.getMapUrl() != null) parkingStation.setMapUrl(body.getMapUrl());
        if (body.getParkingStationImageUrl() != null) {
            parkingStation.setParkingStationImageUrl(body.getParkingStationImageUrl());
        }
        if (body.getMaxNumPetrolCars() != null) {
            parkingStation.setMaxNumPetrolCars(body.getMaxNumPetrolCars());
        }
        if (body.getMaxNumPetrolMotorbikes() != null) {
            parkingStation.setMaxNumPetrolMotorbikes(body.getMaxNumPetrolMotorbikes());
        }
        if (body.getMaxNumMonthlyParkingCards() != null) {
            parkingStation.setMaxNumMonthlyParkingCards(body.getMaxNumMonthlyParkingCards());
        }
        if (body.getMaxNumDailyParkingCards() != null) {
            parkingStation.setMaxNumDailyParkingCards(body.getMaxNumDailyParkingCards());
        }
        if (body.getOpenTime() != null) {
            parkingStation.setOpenTime(body.getOpenTime());
        }
        if (body.getClosedTime() != null) {
            parkingStation.setClosedTime(body.getClosedTime());
        }
        simpleParkingStationRepository.save(parkingStation);

        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
    public ResponseEntity<BaseResponse<Void>> updateAvatarImage(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        Authentication token = SecurityContextUtils.getAuthentication();

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        String fileName = NS.create().parkingStations(parkingStationId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingStation.getAvatarFileId());
        parkingStation.setAvatarFileId(fileId);

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/avatar/file")
    public ResponseEntity<Resource> getAvatarImage(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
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
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        Authentication token = SecurityContextUtils.getAuthentication();

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        String fileName = NS.create().parkingStations(parkingStationId).build() + "/avatar";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        simpleGridFsService.deleteById(parkingStation.getPhoto1FileId());

        parkingStation.setPhoto1FileId(fileId);

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/photo-1/file")
    public ResponseEntity<Resource> getPhoto1Image(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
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
    public ResponseEntity<BaseResponse<ParkingStation>> updateDailyParkingStationParkingFee(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        parkingStation.setDailyParkingFee(body.getDailyParkingFee());
        parkingStation.setDailyPetrolCarParkingFee(body.getDailyPetrolCarParkingFee());
        parkingStation.setDailyPetrolMotorbikeParkingFee(body.getDailyPetrolMotorbikeParkingFee());
        parkingStation.setDailyElectricCarParkingFee(body.getDailyElectricCarParkingFee());
        parkingStation.setDailyElectricMotorbikeParkingFee(body.getDailyElectricMotorbikeParkingFee());
        parkingStation.setUpdatedAt(System.currentTimeMillis());

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<ParkingStation>> updateMonthlyParkingStationParkingFee(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));

        parkingStation.setMonthlyParkingFee(body.getMonthlyParkingFee());
        parkingStation.setMonthlyPetrolCarParkingFee(body.getMonthlyPetrolCarParkingFee());
        parkingStation.setMonthlyPetrolMotorbikeParkingFee(body.getMonthlyPetrolMotorbikeParkingFee());
        parkingStation.setMonthlyElectricCarParkingFee(body.getMonthlyElectricCarParkingFee());
        parkingStation.setMonthlyElectricMotorbikeParkingFee(body.getMonthlyElectricMotorbikeParkingFee());
        parkingStation.setUpdatedAt(System.currentTimeMillis());

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping("/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> updateMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<UpdateParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        List<ParkingStation> toBeUpdated = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
                    try {
                        String parkingStationId = body.getId();
                        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
                        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));
                        if (body.getAddress() != null) parkingStation.setAddress(body.getAddress());
                        if (body.getName() != null) parkingStation.setName(body.getName());
                        parkingStation.setUpdatedAt(System.currentTimeMillis());
                        toBeUpdated.add(parkingStation);
                        return BaseResponse.success();
                    } catch (SafeException e) {
                        return e.toResponse();
                    }
                })
                .collect(Collectors.toList());
        simpleParkingStationRepository.saveAll(toBeUpdated);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatusResponse>> getCurrentStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStationCurrentStatusResponse currentStatusResponse = new ParkingStationCurrentStatusResponse();

        ParkingStation parkingStation = simpleParkingStationRepository
                .findOne(QParkingStation.parkingStation.id.eq(parkingStationObjectId)
                        .and(QParkingStation.parkingStation.headquarterId.eq(headquarterObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));
        autoMapper.map(parkingStation, currentStatusResponse);

        ParkingStationCurrentNumVehicles currentNumVehicles = simpleParkingStationCurrentNumVehiclesRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumVehicles(parkingStationObjectId));
        autoMapper.map(currentNumVehicles, currentStatusResponse);

        ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumParkingCards(parkingStationObjectId));
        autoMapper.map(currentNumParkingCards, currentStatusResponse);

        ParkingStationDeviceStatus deviceStatus = simpleParkingStationDeviceStatusRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationDeviceStatus(parkingStationObjectId));
        autoMapper.map(deviceStatus, currentStatusResponse);

        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumVehicles>> getCurrentNumVehicles(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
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
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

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
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId)));
        simpleParkingStationRepository.deleteById(parkingStation.getId());
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }
}
