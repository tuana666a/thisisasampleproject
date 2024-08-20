package vn.parkngo.cloud.backend.controllers;


import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UpdateParkingStation;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.GeoJsonUtils;
import vn.parkngo.cloud.backend.utils.ResourceNamespaceUtils;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private @Autowired ParkingStationService parkingStationService;
    private @Autowired AuthService authService;

    @GetMapping("/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("List", NS.builder().parkingStations());
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStation> parkingStations = new QueryExecutor<>(mongoTemplate, ParkingStation.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @PostMapping("/parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateParkingStationRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().parkingStations());
        List<ParkingStation> records = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            ParkingStation parkingStation = new ParkingStation();
            parkingStation.setRns(ResourceNamespaceUtils.generateParkingStationNS(parkingStation.getId()));
            parkingStation.setTspDownStreamOpLogUserVehicleCollectionName(ResourceNamespaceUtils.generateParkingStationTspDownStreamOpLogUserVehicleCollectionName(parkingStation.getId()));
            parkingStation.setTspUpstreamSystemLogCollectionName(ResourceNamespaceUtils.generateParkingStationTspUpstreamSystemLogCollectionName(parkingStation.getId()));
            parkingStation.setCode(UUID.randomUUID().toString());

            parkingStation.setName(body.getName());

            parkingStation.setMapUrl(body.getMapUrl());
            parkingStation.setParkingStationImageUrl(body.getParkingStationImageUrl());
            parkingStation.setAddress(body.getAddress());

            parkingStation.setParkingFeeUnit(FeeUnit.VND);

            parkingStation.setCreatedAt(System.currentTimeMillis());
            parkingStation.setUpdatedAt(System.currentTimeMillis());
            records.add(parkingStation);
            return BaseResponse.success(parkingStation);
        }).collect(Collectors.toList());
        simpleParkingStationRepository.saveAll(records);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/parking-stations/codes/{code}")
    public ResponseEntity<BaseResponse<ParkingStation>> getByCode(
            @PathVariable("code") String code
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations().codes(code)));
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStation.getId()));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/parking-stations/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatus>> getStatus(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStationCurrentStatus currentStatusResponse = parkingStationService.getCurrentStatusById(parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }

    @GetMapping("/parking-stations/{parkingStationId}/current-num-parking-cards")
    public ResponseEntity<BaseResponse<ParkingStationCurrentNumParkingCards>> getCurrentNumParkingCards(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        ParkingStationCurrentNumParkingCards currentNumParkingCards = new ParkingStationCurrentNumParkingCards();
        BeanUtils.copyProperties(parkingStation, currentNumParkingCards);
        return ResponseEntity.ok(BaseResponse.success(currentNumParkingCards));
    }

    @PutMapping("/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .nameIfNotNull(body.getName())
                .parkingStationImageUrlIfNotNull(body.getParkingStationImageUrl())
                .addressIfNotNull(body.getAddress())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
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

    @PutMapping("/parking-stations/{parkingStationId}/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ParkingStationDeviceStatus body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .currentNumCamerasIfNotNull(body.getCurrentNumCameras())
                .currentNumTspDevicesIfNotNull(body.getCurrentNumTspDevices())
                .currentNumTspActiveDevicesIfNotNull(body.getCurrentNumTspActiveDevices())
                .currentNumTspInactiveDevicesIfNotNull(body.getCurrentNumTspInactiveDevices())
                .currentNumComputersIfNotNull(body.getCurrentNumComputers())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp/current-num-devices")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateCurrentNumDevicesRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .currentNumCamerasIfNotNull(body.getCurrent_num_cameras())
                .currentNumTspDevicesIfNotNull(body.getCurrent_num_tsp_devices())
                .currentNumTspActiveDevicesIfNotNull(body.getCurrent_num_tsp_active_devices())
                .currentNumTspInactiveDevicesIfNotNull(body.getCurrent_num_tsp_inactive_devices())
                .currentNumComputersIfNotNull(body.getCurrent_num_computers())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/parking-stations/{parkingStationId}/max-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .maxNumVehiclesIfNotNull(body.getMaxNumVehicles())
                .maxNumPetrolCarsIfNotNull(body.getMaxNumPetrolCars())
                .maxNumPetrolMotorbikesIfNotNull(body.getMaxNumPetrolMotorbikes())
                .maxNumElectricCarsIfNotNull(body.getMaxNumElectricCars())
                .maxNumElectricMotorbikesIfNotNull(body.getMaxNumElectricMotorbikes())
                .maxNumBikesIfNotNull(body.getMaxNumBikes())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp/current-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .currentNumVehiclesIfNotNull(body.getCurrent_num_vehicles())
                .currentNumPetrolCarsIfNotNull(body.getCurrent_num_petrol_cars())
                .currentNumPetrolMotorbikesIfNotNull(body.getCurrent_num_petrol_motorbikes())
                .currentNumElectricCarsIfNotNull(body.getCurrent_num_electric_cars())
                .currentNumElectricMotorbikesIfNotNull(body.getCurrent_num_electric_motorbikes())
                .currentNumBikesIfNotNull(body.getCurrent_num_bikes())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(body.getCurrent_num_vehicles()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .maxNumVehiclesIfNotNull(body.getMax_num_vehicles())
                .maxNumPetrolCarsIfNotNull(body.getMax_num_petrol_cars())
                .maxNumPetrolMotorbikesIfNotNull(body.getMax_num_petrol_motorbikes())
                .maxNumElectricCarsIfNotNull(body.getMax_num_electric_cars())
                .maxNumElectricMotorbikesIfNotNull(body.getMax_num_electric_motorbikes())
                .maxNumBikesIfNotNull(body.getMax_num_bikes())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(body.getMax_num_vehicles()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp/current-num-parking-cards")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumParkingCards(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody TspUpdateCurrentNumParkingCardsRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .currentNumDailyParkingCardsIfNotNull(body.getCurrent_num_daily_parking_cards())
                .currentNumInParkingStationParkingCardsIfNotNull(body.getCurrent_num_in_parking_station_parking_cards())
                .currentNumOutParkingStationParkingCardsIfNotNull(body.getCurrent_num_out_parking_station_parking_cards())
                .currentNumMonthlyParkingCardsIfNotNull(body.getCurrent_num_monthly_parking_cards())
                .currentNumActivatedDailyParkingCardsIfNotNull(body.getCurrent_num_activated_daily_parking_cards())
                .currentNumActivatedMonthlyParkingCardsIfNotNull(body.getCurrent_num_activated_monthly_parking_cards())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/parking-stations/{parkingStationId}/geo-location")
    public ResponseEntity<BaseResponse<GeoJsonPoint>> updateGeoLocation(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateParkingStationGeoLocationRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));

        double lat = body.getLat();
        double lng = body.getLng();
        GeoJsonPoint geoLocation = GeoJsonUtils.createPoint(lat, lng);

        Update update = UpdateParkingStation.builder()
                .latitude(lat)
                .longitude(lng)
                .geoLocation(geoLocation)
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));

        return ResponseEntity.ok(BaseResponse.success(geoLocation));
    }

    @PutMapping("/parking-stations/{parkingStationId}/headquarter-id")
    public ResponseEntity<BaseResponse<String>> updateHeadquarterId(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody HeadquarterIdRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        String headquarterId = body.getHeadquarterId();
        Update update = UpdateParkingStation.builder().headquarterId(headquarterId).build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(headquarterId));
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-fee-message")
    public ResponseEntity<BaseResponse<?>> updateParkingFeeMessage(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody StringValueRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder().parkingFeeMessage(body.getValue()).build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/daily-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateDailyParkingFee(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .dailyParkingFeeIfNotNull(body.getDailyParkingFee())
                .dailyPetrolCarParkingFeeIfNotNull(body.getDailyPetrolCarParkingFee())
                .dailyPetrolMotorbikeParkingFeeIfNotNull(body.getDailyPetrolMotorbikeParkingFee())
                .dailyElectricCarParkingFeeIfNotNull(body.getDailyElectricCarParkingFee())
                .dailyElectricMotorbikeParkingFeeIfNotNull(body.getDailyElectricMotorbikeParkingFee())
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateMonthlyParkingFee(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        Update update = UpdateParkingStation.builder()
                .monthlyParkingFeeIfNotNull(body.getMonthlyParkingFee())
                .monthlyPetrolCarParkingFeeIfNotNull(body.getMonthlyPetrolCarParkingFee())
                .monthlyPetrolMotorbikeParkingFeeIfNotNull(body.getMonthlyPetrolMotorbikeParkingFee())
                .monthlyElectricCarParkingFeeIfNotNull(body.getMonthlyElectricCarParkingFee())
                .monthlyElectricMotorbikeParkingFeeIfNotNull(body.getMonthlyElectricMotorbikeParkingFee())
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update, ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/enable-tsp-back-sync")
    public ResponseEntity<BaseResponse<Long>> enableTspBackSync(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().isTspBackSyncEnabled(true).build(),
                ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/disable-tsp-back-sync")
    public ResponseEntity<BaseResponse<Long>> disableTspBackSync(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().isTspBackSyncEnabled(false).build(),
                ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().parkingStations(parkingStationId));

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

        simpleParkingStationRepository.deleteById(parkingStationId);
        rabbitTemplate.convertAndSend(QueueName.DELETE_PARKING_STATION_LINKING_BY_PARKING_STATION_ID, parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @PutMapping("/parking-stations")
    public ResponseEntity<BaseResponse<Integer>> updateMany(
            @Valid @RequestBody ManyRequest<UpdateParkingStationRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations());
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingStation.class);
        for (UpdateParkingStationRequest body : bodies.getData()) {
            String parkingStationId = body.getId();
            Update update = UpdateParkingStation.builder()
                    .addressIfNotNull(body.getAddress())
                    .nameIfNotNull(body.getName())
                    .updatedAt(System.currentTimeMillis())
                    .build();
            bulkOps.updateOne(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)), update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @DeleteMapping("/parking-stations")
    public ResponseEntity<BaseResponse<Long>> deleteMany(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().parkingStations());
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        DeleteResult deleteResult = mongoTemplate.remove(new Query(new QueryExecutor<>(mongoTemplate, ParkingStation.class)
                .opts(opts)
                .queries(queries)
                .buildCriteria()), ParkingStation.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @PostMapping("/parking-stations/{parkingStationId}/ping")
    public ResponseEntity<BaseResponse<Long>> ping(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        long lastPingAt = System.currentTimeMillis();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().lastPingAt(lastPingAt).build(),
                ParkingStation.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(lastPingAt));
    }
}
