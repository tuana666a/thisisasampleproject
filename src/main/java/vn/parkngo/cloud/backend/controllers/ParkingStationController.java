package vn.parkngo.cloud.backend.controllers;


import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDeviceStatusRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.utils.*;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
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

    @GetMapping()
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        List<ParkingStation> parkingStations = new QueryExecutor<>(ParkingStation.class)
                .builder(new QueryBuilder().queries(queries)
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ParkingStation parkingStation = simpleParkingStationRepository.findById(ObjectIdUtils.force(parkingStationId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/codes/{parkingStationCode}")
    public ResponseEntity<BaseResponse<ParkingStation>> getByCode(
            @PathVariable("parkingStationCode") String parkingStationCode
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findByParkingStationCode(parkingStationCode)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations().codes(parkingStationCode)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatusResponse>> getStatus(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStationCurrentStatusResponse currentStatusResponse = parkingStationService.getCurrentStatusById(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }

    @GetMapping("/{parkingStationId}/current-num-parking-cards")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumParkingCards>> getCurrentNumParkingCards(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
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
        if (body.getName() != null) update.set(UParkingStation.name, body.getName());
        if (body.getParkingStationImageUrl() != null) update.set(UParkingStation.parkingStationImageUrl, body.getParkingStationImageUrl());
        if (body.getAddress() != null) update.set(UParkingStation.address, body.getAddress());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingStationObjectId), update, ParkingStation.class);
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
        if (body.getCurrentNumVehicles() != null) update.set(UParkingStationCurrentNumVehicles.currentNumVehicles, body.getCurrentNumVehicles());
        if (body.getCurrentNumPetrolCars() != null) update.set(UParkingStationCurrentNumVehicles.currentNumPetrolCars, body.getCurrentNumPetrolCars());
        if (body.getCurrentNumPetrolMotorbikes() != null) update.set(UParkingStationCurrentNumVehicles.currentNumPetrolMotorbikes, body.getCurrentNumPetrolMotorbikes());
        if (body.getCurrentNumElectricCars() != null) update.set(UParkingStationCurrentNumVehicles.currentNumElectricCars, body.getCurrentNumElectricCars());
        if (body.getCurrentNumElectricMotorbikes() != null) update.set(UParkingStationCurrentNumVehicles.currentNumElectricMotorbikes, body.getCurrentNumElectricMotorbikes());
        if (body.getCurrentNumBikes() != null) update.set(UParkingStationCurrentNumVehicles.currentNumBikes, body.getCurrentNumBikes());

        mongoTemplate.upsert(QQuery.idIs(parkingStationObjectId), update, ParkingStationCurrentNumVehicles.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ParkingStationDeviceStatus body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        if (body.getCurrentNumCameras() != null) update.set(UParkingStationDeviceStatus.currentNumCameras, body.getCurrentNumCameras());
        if (body.getCurrentNumTspDevices() != null) update.set(UParkingStationDeviceStatus.currentNumTspDevices, body.getCurrentNumTspDevices());
        if (body.getCurrentNumTspDevices() != null) update.set(UParkingStationDeviceStatus.currentNumTspActiveDevices, body.getCurrentNumTspActiveDevices());
        if (body.getCurrentNumTspInactiveDevices() != null) update.set(UParkingStationDeviceStatus.currentNumTspInactiveDevices, body.getCurrentNumTspInactiveDevices());
        if (body.getCurrentNumComputers() != null) update.set(UParkingStationDeviceStatus.currentNumComputers, body.getCurrentNumComputers());

        mongoTemplate.upsert(QQuery.idIs(parkingStationObjectId), update, ParkingStationDeviceStatus.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateCurrentNumDevicesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        Update update = new Update();
        if (body.getCurrent_num_cameras() != null) update.set(UParkingStationDeviceStatus.currentNumCameras, body.getCurrent_num_cameras());
        if (body.getCurrent_num_tsp_devices() != null) update.set(UParkingStationDeviceStatus.currentNumTspDevices, body.getCurrent_num_tsp_devices());
        if (body.getCurrent_num_tsp_active_devices() != null) update.set(UParkingStationDeviceStatus.currentNumTspActiveDevices, body.getCurrent_num_tsp_active_devices());
        if (body.getCurrent_num_tsp_inactive_devices() != null) update.set(UParkingStationDeviceStatus.currentNumTspInactiveDevices, body.getCurrent_num_tsp_inactive_devices());
        if (body.getCurrent_num_computers() != null) update.set(UParkingStationDeviceStatus.currentNumComputers, body.getCurrent_num_computers());

        mongoTemplate.upsert(QQuery.idIs(parkingStationObjectId), update, ParkingStationDeviceStatus.class);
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
        if (body.getMaxNumVehicles() != null) update.set(UParkingStation.maxNumVehicles, body.getMaxNumVehicles());
        if (body.getMaxNumPetrolCars() != null) update.set(UParkingStation.maxNumPetrolCars, body.getMaxNumPetrolCars());
        if (body.getMaxNumPetrolMotorbikes() != null) update.set(UParkingStation.maxNumPetrolMotorbikes, body.getMaxNumPetrolMotorbikes());
        if (body.getMaxNumElectricCars() != null) update.set(UParkingStation.maxNumElectricCars, body.getMaxNumElectricCars());
        if (body.getMaxNumElectricMotorbikes() != null) update.set(UParkingStation.maxNumElectricMotorbikes, body.getMaxNumElectricMotorbikes());
        if (body.getMaxNumBikes() != null) update.set(UParkingStation.maxNumBikes, body.getMaxNumBikes());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingStationObjectId), update, ParkingStation.class);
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
        if (body.getCurrent_num_vehicles() != null) update.set(UParkingStationCurrentNumVehicles.currentNumVehicles, body.getCurrent_num_vehicles());
        if (body.getCurrent_num_petrol_cars() != null) update.set(UParkingStationCurrentNumVehicles.currentNumPetrolCars, body.getCurrent_num_petrol_cars());
        if (body.getCurrent_num_petrol_motorbikes() != null) update.set(UParkingStationCurrentNumVehicles.currentNumPetrolMotorbikes, body.getCurrent_num_petrol_motorbikes());
        if (body.getCurrent_num_electric_cars() != null) update.set(UParkingStationCurrentNumVehicles.currentNumElectricCars, body.getCurrent_num_electric_cars());
        if (body.getCurrent_num_electric_motorbikes() != null) update.set(UParkingStationCurrentNumVehicles.currentNumElectricMotorbikes, body.getCurrent_num_electric_motorbikes());
        if (body.getCurrent_num_bikes() != null) update.set(UParkingStationCurrentNumVehicles.currentNumBikes, body.getCurrent_num_bikes());

        mongoTemplate.upsert(QQuery.idIs(parkingStationObjectId), update, ParkingStationCurrentNumVehicles.class);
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
        if (body.getMax_num_vehicles() != null) update.set(UParkingStation.maxNumVehicles, body.getMax_num_vehicles());
        if (body.getMax_num_petrol_cars() != null) update.set(UParkingStation.maxNumPetrolCars, body.getMax_num_petrol_cars());
        if (body.getMax_num_petrol_motorbikes() != null) update.set(UParkingStation.maxNumPetrolMotorbikes, body.getMax_num_petrol_motorbikes());
        if (body.getMax_num_electric_cars() != null) update.set(UParkingStation.maxNumElectricCars, body.getMax_num_electric_cars());
        if (body.getMax_num_electric_motorbikes() != null) update.set(UParkingStation.maxNumElectricMotorbikes, body.getMax_num_electric_motorbikes());
        if (body.getMax_num_bikes() != null) update.set(UParkingStation.maxNumBikes, body.getMax_num_bikes());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingStationObjectId), update, ParkingStation.class);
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
        if (body.getCurrent_num_daily_parking_cards() != null) {
            update.set(UParkingStationCurrentNumParkingCards.currentNumDailyParkingCards, body.getCurrent_num_daily_parking_cards());
        }
        if (body.getCurrent_num_in_parking_station_parking_cards() != null) {
            update.set(UParkingStationCurrentNumParkingCards.currentNumInParkingStationParkingCards, body.getCurrent_num_in_parking_station_parking_cards());
        }
        if (body.getCurrent_num_out_parking_station_parking_cards() != null) {
            update.set(UParkingStationCurrentNumParkingCards.currentNumOutParkingStationParkingCards, body.getCurrent_num_out_parking_station_parking_cards());
        }
        if (body.getCurrent_num_monthly_parking_cards() != null) {
            update.set(UParkingStationCurrentNumParkingCards.currentNumMonthlyParkingCards, body.getCurrent_num_monthly_parking_cards());
        }
        if (body.getCurrent_num_activated_daily_parking_cards() != null) {
            update.set(UParkingStationCurrentNumParkingCards.currentNumActivatedDailyParkingCards, body.getCurrent_num_activated_daily_parking_cards());
        }
        if (body.getCurrent_num_activated_monthly_parking_cards() != null) {
            update.set(UParkingStationCurrentNumParkingCards.currentNumActivatedMonthlyParkingCards, body.getCurrent_num_activated_monthly_parking_cards());
        }
        mongoTemplate.upsert(QQuery.idIs(parkingStationObjectId), update, ParkingStationCurrentNumParkingCards.class);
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
        update.set(UParkingStation.latitude, lat);
        update.set(UParkingStation.longitude, lng);
        update.set(UParkingStation.geoLocation, geoLocation);
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingStationObjectId), update, ParkingStation.class);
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

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingStationObjectId),
                Update.update(UParkingStation.headquarterId, headquarterObjectId),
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
        if (body.getDailyParkingFee() != null) update.set(UParkingStation.dailyParkingFee, body.getDailyParkingFee());
        if (body.getDailyElectricCarParkingFee() != null) update.set(UParkingStation.dailyPetrolCarParkingFee, body.getDailyPetrolCarParkingFee());
        if (body.getDailyPetrolMotorbikeParkingFee() != null) update.set(UParkingStation.dailyPetrolMotorbikeParkingFee, body.getDailyPetrolMotorbikeParkingFee());
        if (body.getDailyElectricCarParkingFee() != null) update.set(UParkingStation.dailyElectricCarParkingFee, body.getDailyElectricCarParkingFee());
        if (body.getDailyElectricMotorbikeParkingFee() != null) update.set(UParkingStation.dailyElectricMotorbikeParkingFee, body.getDailyElectricMotorbikeParkingFee());
        update.set(UParkingStation.updatedAt, System.currentTimeMillis());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingStationObjectId), update, ParkingStation.class);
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
        if (body.getMonthlyParkingFee() != null) update.set(UParkingStation.monthlyParkingFee, body.getMonthlyParkingFee());
        if (body.getMonthlyPetrolCarParkingFee() != null) update.set(UParkingStation.monthlyPetrolCarParkingFee, body.getMonthlyPetrolCarParkingFee());
        if (body.getMonthlyPetrolMotorbikeParkingFee() != null) update.set(UParkingStation.monthlyPetrolMotorbikeParkingFee, body.getMonthlyPetrolMotorbikeParkingFee());
        if (body.getMonthlyElectricCarParkingFee() != null) update.set(UParkingStation.monthlyElectricCarParkingFee, body.getMonthlyElectricCarParkingFee());
        if (body.getMonthlyElectricMotorbikeParkingFee() != null) update.set(UParkingStation.monthlyElectricMotorbikeParkingFee, body.getMonthlyElectricMotorbikeParkingFee());
        update.set(UParkingStation.updatedAt, System.currentTimeMillis());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(parkingStationObjectId), update, ParkingStation.class);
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
        rabbitTemplate.convertAndSend(NS.PARKING_STATION, RoutingKey.DELETED, parkingStationId);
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
            if (body.getAddress() != null) update.set(UParkingStation.address, body.getAddress());
            if (body.getName() != null) update.set(UParkingStation.name, body.getName());
            update.set(UParkingStation.updatedAt, System.currentTimeMillis());
            Query q = new Query(CCriteria.idIs(parkingStationObjectId));
            bulkOps.updateOne(q, update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }
}
