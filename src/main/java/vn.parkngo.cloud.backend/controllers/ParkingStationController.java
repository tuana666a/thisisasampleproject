package vn.parkngo.cloud.backend.controllers;


import com.mongodb.client.result.UpdateResult;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.payloads.TspUpdateCurrentNumDevicesRequest;
import vn.parkngo.cloud.backend.utils.GeoJsonUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumParkingCards;
import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumVehicles;
import vn.parkngo.cloud.backend.models.ParkingStationDeviceStatus;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDeviceStatusRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import com.tuana9a.merij.QueryExecutor;
import com.tuana9a.merij.exceptions.MerijException;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
    private AutoMapper autoMapper;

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

    @GetMapping()
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, MerijException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        List<ParkingStation> parkingStations = new QueryExecutor<>(ParkingStation.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @PostMapping()
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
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
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ParkingStation parkingStation = simpleParkingStationRepository.findById(ObjectIdUtils.requireObjectId(parkingStationId))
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
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStationCurrentStatusResponse currentStatusResponse = new ParkingStationCurrentStatusResponse();

        ParkingStation parkingStation = simpleParkingStationRepository.findById(ObjectIdUtils.requireObjectId(parkingStationId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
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

    @GetMapping("/{parkingStationId}/current-num-parking-cards")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumParkingCards>> getCurrentNumParkingCards(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumParkingCards(parkingStationObjectId));

        return ResponseEntity.ok(BaseResponse.success(currentNumParkingCards));
    }

    @PutMapping("/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ParkingStation parkingStation = simpleParkingStationRepository.findById(ObjectIdUtils.requireObjectId(parkingStationId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        parkingStation.setCreatedAt(System.currentTimeMillis());
        parkingStation.setName(body.getName());
        parkingStation.setParkingStationImageUrl(body.getParkingStationImageUrl());
        parkingStation.setAddress(body.getAddress());

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping("/{parkingStationId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStationCurrentNumVehicles parkingStationCurrentNumVehicles = simpleParkingStationCurrentNumVehiclesRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumVehicles(parkingStationObjectId));

        parkingStationCurrentNumVehicles.setCurrentNumVehicles(body.getCurrentNumVehicles());
        parkingStationCurrentNumVehicles.setCurrentNumPetrolCars(body.getCurrentNumPetrolCars());
        parkingStationCurrentNumVehicles.setCurrentNumPetrolMotorbikes(body.getCurrentNumPetrolMotorbikes());
        parkingStationCurrentNumVehicles.setCurrentNumElectricCars(body.getCurrentNumElectricCars());
        parkingStationCurrentNumVehicles.setCurrentNumElectricMotorbikes(body.getCurrentNumElectricMotorbikes());
        parkingStationCurrentNumVehicles.setCurrentNumBikes(body.getCurrentNumBikes());

        simpleParkingStationCurrentNumVehiclesRepository.save(parkingStationCurrentNumVehicles);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ParkingStationDeviceStatus body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStationDeviceStatus parkingStationDeviceStatus = simpleParkingStationDeviceStatusRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationDeviceStatus(parkingStationObjectId));

        parkingStationDeviceStatus.setCurrentNumCameras(body.getCurrentNumCameras());
        parkingStationDeviceStatus.setCurrentNumTspDevices(body.getCurrentNumTspDevices());
        parkingStationDeviceStatus.setCurrentNumTspActiveDevices(body.getCurrentNumTspActiveDevices());
        parkingStationDeviceStatus.setCurrentNumTspInactiveDevices(body.getCurrentNumTspInactiveDevices());
        parkingStationDeviceStatus.setCurrentNumComputers(body.getCurrentNumComputers());

        simpleParkingStationDeviceStatusRepository.save(parkingStationDeviceStatus);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateCurrentNumDevicesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStationDeviceStatus parkingStationDeviceStatus = simpleParkingStationDeviceStatusRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationDeviceStatus(parkingStationObjectId));

        parkingStationDeviceStatus.setCurrentNumCameras(body.getCurrent_num_cameras());
        parkingStationDeviceStatus.setCurrentNumTspDevices(body.getCurrent_num_tsp_devices());
        parkingStationDeviceStatus.setCurrentNumTspActiveDevices(body.getCurrent_num_tsp_active_devices());
        parkingStationDeviceStatus.setCurrentNumTspInactiveDevices(body.getCurrent_num_tsp_inactive_devices());
        parkingStationDeviceStatus.setCurrentNumComputers(body.getCurrent_num_computers());

        simpleParkingStationDeviceStatusRepository.save(parkingStationDeviceStatus);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/max-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        parkingStation.setMaxNumVehicles(body.getMaxNumVehicles());
        parkingStation.setMaxNumPetrolCars(body.getMaxNumPetrolCars());
        parkingStation.setMaxNumPetrolMotorbikes(body.getMaxNumPetrolMotorbikes());
        parkingStation.setMaxNumElectricCars(body.getMaxNumElectricCars());
        parkingStation.setMaxNumElectricMotorbikes(body.getMaxNumElectricMotorbikes());
        parkingStation.setMaxNumBikes(body.getMaxNumBikes());

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/current-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStationCurrentNumVehicles parkingStationCurrentNumVehicles = simpleParkingStationCurrentNumVehiclesRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumVehicles(parkingStationObjectId));

        parkingStationCurrentNumVehicles.setCurrentNumVehicles(body.getCurrent_num_vehicles());
        parkingStationCurrentNumVehicles.setCurrentNumPetrolCars(body.getCurrent_num_petrol_cars());
        parkingStationCurrentNumVehicles.setCurrentNumPetrolMotorbikes(body.getCurrent_num_petrol_motorbikes());
        parkingStationCurrentNumVehicles.setCurrentNumElectricCars(body.getCurrent_num_electric_cars());
        parkingStationCurrentNumVehicles.setCurrentNumElectricMotorbikes(body.getCurrent_num_electric_motorbikes());
        parkingStationCurrentNumVehicles.setCurrentNumBikes(body.getCurrent_num_bikes());

        simpleParkingStationCurrentNumVehiclesRepository.save(parkingStationCurrentNumVehicles);
        return ResponseEntity.ok(BaseResponse.success(body.getCurrent_num_vehicles()));
    }

    @PutMapping("/{parkingStationId}/tsp/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        parkingStation.setMaxNumVehicles(body.getMax_num_vehicles());
        parkingStation.setMaxNumPetrolCars(body.getMax_num_petrol_cars());
        parkingStation.setMaxNumPetrolMotorbikes(body.getMax_num_petrol_motorbikes());
        parkingStation.setMaxNumElectricCars(body.getMax_num_electric_cars());
        parkingStation.setMaxNumElectricMotorbikes(body.getMax_num_electric_motorbikes());
        parkingStation.setMaxNumBikes(body.getMax_num_bikes());

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(body.getMax_num_vehicles()));
    }

    @PutMapping("/{parkingStationId}/tsp/current-num-parking-cards")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumParkingCards(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateCurrentNumParkingCardsRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(parkingStationObjectId)
                .orElse(new ParkingStationCurrentNumParkingCards(parkingStationObjectId));

        currentNumParkingCards.setCurrentNumDailyParkingCards(body.getCurrent_num_daily_parking_cards());
        currentNumParkingCards.setCurrentNumInParkingStationParkingCards(body.getCurrent_num_in_parking_station_parking_cards());
        currentNumParkingCards.setCurrentNumOutParkingStationParkingCards(body.getCurrent_num_out_parking_station_parking_cards());
        currentNumParkingCards.setCurrentNumMonthlyParkingCards(body.getCurrent_num_monthly_parking_cards());
        currentNumParkingCards.setCurrentNumActivatedDailyParkingCards(body.getCurrent_num_activated_daily_parking_cards());
        currentNumParkingCards.setCurrentNumActivatedMonthlyParkingCards(body.getCurrent_num_activated_monthly_parking_cards());

        simpleParkingStationCurrentNumParkingCardsRepository.save(currentNumParkingCards);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/geo-location")
    public ResponseEntity<BaseResponse<GeoJsonPoint>> updateGeoLocation(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationGeoLocationRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        double lat = body.getLat();
        double lng = body.getLng();
        GeoJsonPoint geoLocation = GeoJsonUtils.createPoint(lat, lng);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        parkingStation.setLatitude(lat);
        parkingStation.setLongitude(lng);
        parkingStation.setGeoLocation(geoLocation);

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(geoLocation));
    }

    @PutMapping("/{parkingStationId}/headquarter-id")
    public ResponseEntity<BaseResponse<String>> updateHeadquarterId(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody HeadquarterIdRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(body.getHeadquarterId());

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(parkingStationObjectId)), Update.update("headquarterId", headquarterObjectId), ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().parkingStations(parkingStationId));
        }

        return ResponseEntity.ok(BaseResponse.success(headquarterObjectId.toString()));
    }

    @PutMapping("/{parkingStationId}/daily-parking-fee")
    public ResponseEntity<BaseResponse<ParkingStation>> updateDailyParkingFee(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        parkingStation.setDailyParkingFee(body.getDailyParkingFee());
        parkingStation.setDailyPetrolCarParkingFee(body.getDailyPetrolCarParkingFee());
        parkingStation.setDailyPetrolMotorbikeParkingFee(body.getDailyPetrolMotorbikeParkingFee());
        parkingStation.setDailyElectricCarParkingFee(body.getDailyElectricCarParkingFee());
        parkingStation.setDailyElectricMotorbikeParkingFee(body.getDailyElectricMotorbikeParkingFee());
        parkingStation.setUpdatedAt(System.currentTimeMillis());

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping("/{parkingStationId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<ParkingStation>> updateMonthlyParkingFee(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        parkingStation.setMonthlyParkingFee(body.getMonthlyParkingFee());
        parkingStation.setMonthlyPetrolCarParkingFee(body.getMonthlyPetrolCarParkingFee());
        parkingStation.setMonthlyPetrolMotorbikeParkingFee(body.getMonthlyPetrolMotorbikeParkingFee());
        parkingStation.setMonthlyElectricCarParkingFee(body.getMonthlyElectricCarParkingFee());
        parkingStation.setMonthlyElectricMotorbikeParkingFee(body.getMonthlyElectricMotorbikeParkingFee());
        parkingStation.setUpdatedAt(System.currentTimeMillis());

        simpleParkingStationRepository.save(parkingStation);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @DeleteMapping("/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        simpleParkingStationRepository.deleteById(parkingStationObjectId);
        rabbitTemplate.convertAndSend(NS.PARKING_STATION, RoutingKey.DELETED, parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping()
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> updateMany(
            @Valid @RequestBody ManyRequest<UpdateParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        List<ParkingStation> toBeUpdated = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
                    try {
                        String parkingStationId = body.getId();
                        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
                        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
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
}
