package vn.parkngo.cloud.backend.controllers;


import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.ActionCode;
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDeviceStatusRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.*;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private SimpleParkingStationCurrentNumVehiclesRepository simpleParkingStationCurrentNumVehiclesRepository;

    @Autowired
    private SimpleParkingStationDeviceStatusRepository simpleParkingStationDeviceStatusRepository;

    @Autowired
    private SimpleParkingStationCurrentNumParkingCardsRepository simpleParkingStationCurrentNumParkingCardsRepository;
    private @Autowired ParkingStationService parkingStationService;
    private @Autowired PermissionService permissionService;

    @GetMapping()
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        Opts opts = new Opts();
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<ParkingStation> parkingStations = mongoTemplate.find(query, ParkingStation.class);
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @PostMapping()
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        List<ParkingStation> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            ParkingStation parkingStation = new ParkingStation();
            parkingStation.setCode(UUID.randomUUID().toString());
            parkingStation.setName(body.getName());

            parkingStation.setMapUrl(body.getMapUrl());
            parkingStation.setParkingStationImageUrl(body.getParkingStationImageUrl());
            parkingStation.setAddress(body.getAddress());

            parkingStation.setParkingFeeUnit(FeeUnit.VND);

            parkingStation.setCreatedAt(System.currentTimeMillis());
            parkingStation.setUpdatedAt(System.currentTimeMillis());
            toBeInserted.add(parkingStation);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simpleParkingStationRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        permissionService.verifyRegex(ActionCode.READ, NS.create().parkingStations(parkingStationId).build());
        ParkingStation parkingStation = simpleParkingStationRepository.findById(ObjectIdUtils.force(parkingStationId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/codes/{code}")
    public ResponseEntity<BaseResponse<ParkingStation>> getByCode(
            @PathVariable("code") String code
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations().codes(code)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatusResponse>> getStatus(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStationCurrentStatusResponse currentStatusResponse = parkingStationService.getCurrentStatusById(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }

    @GetMapping("/{parkingStationId}/current-num-parking-cards")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumParkingCards>> getCurrentNumParkingCards(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumParkingCards(parkingStationObjectId));

        return ResponseEntity.ok(BaseResponse.success(currentNumParkingCards));
    }

    @PutMapping("/{parkingStationId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        Update update = new Update();
        UpdateParkingStation.nameIfNotNull(update, body.getName());
        UpdateParkingStation.parkingStationImageUrlIfNotNull(update, body.getParkingStationImageUrl());
        UpdateParkingStation.addressIfNotNull(update, body.getAddress());
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStationCurrentNumVehicles.currentNumVehiclesIfNotNull(update, body.getCurrentNumVehicles());
        UpdateParkingStationCurrentNumVehicles.currentNumPetrolCarsIfNotNull(update, body.getCurrentNumPetrolCars());
        UpdateParkingStationCurrentNumVehicles.currentNumPetrolMotorbikesIfNotNull(update, body.getCurrentNumPetrolMotorbikes());
        UpdateParkingStationCurrentNumVehicles.currentNumElectricCarsIfNotNull(update, body.getCurrentNumElectricCars());
        UpdateParkingStationCurrentNumVehicles.currentNumElectricMotorbikesIfNotNull(update, body.getCurrentNumElectricMotorbikes());
        UpdateParkingStationCurrentNumVehicles.currentNumBikesIfNotNull(update, body.getCurrentNumBikes());

        mongoTemplate.upsert(Q.id(parkingStationObjectId), update, ParkingStationCurrentNumVehicles.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ParkingStationDeviceStatus body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStationDeviceStatus.currentNumCamerasIfNotNull(update, body.getCurrentNumCameras());
        UpdateParkingStationDeviceStatus.currentNumTspDevicesIfNotNull(update, body.getCurrentNumTspDevices());
        UpdateParkingStationDeviceStatus.currentNumTspActiveDevicesIfNotNull(update, body.getCurrentNumTspActiveDevices());
        UpdateParkingStationDeviceStatus.currentNumTspInactiveDevicesIfNotNull(update, body.getCurrentNumTspInactiveDevices());
        UpdateParkingStationDeviceStatus.currentNumComputersIfNotNull(update, body.getCurrentNumComputers());

        mongoTemplate.upsert(Q.id(parkingStationObjectId), update, ParkingStationDeviceStatus.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateCurrentNumDevicesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStationDeviceStatus.currentNumCamerasIfNotNull(update, body.getCurrent_num_cameras());
        UpdateParkingStationDeviceStatus.currentNumTspDevicesIfNotNull(update, body.getCurrent_num_tsp_devices());
        UpdateParkingStationDeviceStatus.currentNumTspActiveDevicesIfNotNull(update, body.getCurrent_num_tsp_active_devices());
        UpdateParkingStationDeviceStatus.currentNumTspInactiveDevicesIfNotNull(update, body.getCurrent_num_tsp_inactive_devices());
        UpdateParkingStationDeviceStatus.currentNumComputersIfNotNull(update, body.getCurrent_num_computers());

        mongoTemplate.upsert(Q.id(parkingStationObjectId), update, ParkingStationDeviceStatus.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/max-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStation.maxNumVehiclesIfNotNull(update, body.getMaxNumVehicles());
        UpdateParkingStation.maxNumPetrolCarsIfNotNull(update, body.getMaxNumPetrolCars());
        UpdateParkingStation.maxNumPetrolMotorbikesIfNotNull(update, body.getMaxNumPetrolMotorbikes());
        UpdateParkingStation.maxNumElectricCarsIfNotNull(update, body.getMaxNumElectricCars());
        UpdateParkingStation.maxNumElectricMotorbikesIfNotNull(update, body.getMaxNumElectricMotorbikes());
        UpdateParkingStation.maxNumBikesIfNotNull(update, body.getMaxNumBikes());
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/current-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStationCurrentNumVehicles.currentNumVehiclesIfNotNull(update, body.getCurrent_num_vehicles());
        UpdateParkingStationCurrentNumVehicles.currentNumPetrolCarsIfNotNull(update, body.getCurrent_num_petrol_cars());
        UpdateParkingStationCurrentNumVehicles.currentNumPetrolMotorbikesIfNotNull(update, body.getCurrent_num_petrol_motorbikes());
        UpdateParkingStationCurrentNumVehicles.currentNumElectricCarsIfNotNull(update, body.getCurrent_num_electric_cars());
        UpdateParkingStationCurrentNumVehicles.currentNumElectricMotorbikesIfNotNull(update, body.getCurrent_num_electric_motorbikes());
        UpdateParkingStationCurrentNumVehicles.currentNumBikesIfNotNull(update, body.getCurrent_num_bikes());

        mongoTemplate.upsert(Q.id(parkingStationObjectId), update, ParkingStationCurrentNumVehicles.class);
        return ResponseEntity.ok(BaseResponse.success(body.getCurrent_num_vehicles()));
    }

    @PutMapping("/{parkingStationId}/tsp/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        Update update = new Update();
        UpdateParkingStation.maxNumVehiclesIfNotNull(update, body.getMax_num_vehicles());
        UpdateParkingStation.maxNumPetrolCarsIfNotNull(update, body.getMax_num_petrol_cars());
        UpdateParkingStation.maxNumPetrolMotorbikesIfNotNull(update, body.getMax_num_petrol_motorbikes());
        UpdateParkingStation.maxNumElectricCarsIfNotNull(update, body.getMax_num_electric_cars());
        UpdateParkingStation.maxNumElectricMotorbikesIfNotNull(update, body.getMax_num_electric_motorbikes());
        UpdateParkingStation.maxNumBikesIfNotNull(update, body.getMax_num_bikes());
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(body.getMax_num_vehicles()));
    }

    @PutMapping("/{parkingStationId}/tsp/current-num-parking-cards")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumParkingCards(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateCurrentNumParkingCardsRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        Update update = new Update();
        UpdateParkingStationCurrentNumParkingCards.currentNumDailyParkingCardsIfNotNull(update, body.getCurrent_num_daily_parking_cards());
        UpdateParkingStationCurrentNumParkingCards.currentNumInParkingStationParkingCardsIfNotNull(update, body.getCurrent_num_in_parking_station_parking_cards());
        UpdateParkingStationCurrentNumParkingCards.currentNumOutParkingStationParkingCardsIfNotNull(update, body.getCurrent_num_out_parking_station_parking_cards());
        UpdateParkingStationCurrentNumParkingCards.currentNumMonthlyParkingCardsIfNotNull(update, body.getCurrent_num_monthly_parking_cards());
        UpdateParkingStationCurrentNumParkingCards.currentNumActivatedDailyParkingCardsIfNotNull(update, body.getCurrent_num_activated_daily_parking_cards());
        UpdateParkingStationCurrentNumParkingCards.currentNumActivatedMonthlyParkingCardsIfNotNull(update, body.getCurrent_num_activated_monthly_parking_cards());
        mongoTemplate.upsert(Q.id(parkingStationObjectId), update, ParkingStationCurrentNumParkingCards.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/geo-location")
    public ResponseEntity<BaseResponse<GeoJsonPoint>> updateGeoLocation(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationGeoLocationRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        double lat = body.getLat();
        double lng = body.getLng();
        GeoJsonPoint geoLocation = GeoJsonUtils.createPoint(lat, lng);

        Update update = new Update();
        UpdateParkingStation.latitude(update, lat);
        UpdateParkingStation.longitude(update, lng);
        UpdateParkingStation.geoLocation(update, geoLocation);
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));

        return ResponseEntity.ok(BaseResponse.success(geoLocation));
    }

    @PutMapping("/{parkingStationId}/headquarter-id")
    public ResponseEntity<BaseResponse<String>> updateHeadquarterId(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody HeadquarterIdRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId headquarterObjectId = ObjectIdUtils.force(body.getHeadquarterId());

        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId),
                UpdateParkingStation.headquarterId(headquarterObjectId),
                ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));

        return ResponseEntity.ok(BaseResponse.success(headquarterObjectId.toString()));
    }

    @PutMapping("/{parkingStationId}/daily-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateDailyParkingFee(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStation.dailyParkingFeeIfNotNull(update, body.getDailyParkingFee());
        UpdateParkingStation.dailyPetrolCarParkingFeeIfNotNull(update, body.getDailyPetrolCarParkingFee());
        UpdateParkingStation.dailyPetrolMotorbikeParkingFeeIfNotNull(update, body.getDailyPetrolMotorbikeParkingFee());
        UpdateParkingStation.dailyElectricCarParkingFeeIfNotNull(update, body.getDailyElectricCarParkingFee());
        UpdateParkingStation.dailyElectricMotorbikeParkingFeeIfNotNull(update, body.getDailyElectricMotorbikeParkingFee());
        update.set(UpdateParkingStation.updatedAt, System.currentTimeMillis());

        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateMonthlyParkingFee(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        UpdateParkingStation.monthlyParkingFeeIfNotNull(update, body.getMonthlyParkingFee());
        UpdateParkingStation.monthlyPetrolCarParkingFeeIfNotNull(update, body.getMonthlyPetrolCarParkingFee());
        UpdateParkingStation.monthlyPetrolMotorbikeParkingFeeIfNotNull(update, body.getMonthlyPetrolMotorbikeParkingFee());
        UpdateParkingStation.monthlyElectricCarParkingFeeIfNotNull(update, body.getMonthlyElectricCarParkingFee());
        UpdateParkingStation.monthlyElectricMotorbikeParkingFeeIfNotNull(update, body.getMonthlyElectricMotorbikeParkingFee());
        update.set(UpdateParkingStation.updatedAt, System.currentTimeMillis());

        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/enable-tsp-back-sync")
    public ResponseEntity<BaseResponse<Long>> enableTspBackSync(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), UpdateParkingStation.isTspBackSyncEnabled(true), ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/disable-tsp-back-sync")
    public ResponseEntity<BaseResponse<Long>> disableTspBackSync(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(parkingStationObjectId), UpdateParkingStation.isTspBackSyncEnabled(false), ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        simpleParkingStationRepository.deleteById(parkingStationObjectId);
        rabbitTemplate.convertAndSend(QueueName.DELETE_PARKING_STATION_LINKING_BY_PARKING_STATION_ID, parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping()
    public ResponseEntity<BaseResponse<Integer>> updateMany(
            @Valid @RequestBody ManyRequest<UpdateParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingStation.class);
        for (UpdateParkingStationRequest body : bodies.getData()) {
            String parkingStationId = body.getId();
            ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
            Update update = new Update();
            UpdateParkingStation.addressIfNotNull(update, body.getAddress());
            UpdateParkingStation.nameIfNotNull(update, body.getName());
            update.set(UpdateParkingStation.updatedAt, System.currentTimeMillis());
            Query q = new Query(C.id(parkingStationObjectId));
            bulkOps.updateOne(q, update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }
}
