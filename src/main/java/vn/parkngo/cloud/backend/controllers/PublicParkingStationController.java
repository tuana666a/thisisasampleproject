package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumParkingCards;
import vn.parkngo.cloud.backend.models.ParkingStationCurrentNumVehicles;
import vn.parkngo.cloud.backend.models.ParkingStationDeviceStatus;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ParkingStationCurrentStatusResponse;
import vn.parkngo.cloud.backend.payloads.ParkingStationGeoResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDeviceStatusRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.GeoJsonUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController()
@Validated
@RequestMapping("/api/public/parking-stations")
public class PublicParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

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
    ) throws QueryResolverException, AutoMapperException {
        List<ParkingStation> parkingStations = new QueryExecutor<>(ParkingStation.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @GetMapping("/nearby")
    public ResponseEntity<BaseResponse<List<ParkingStationGeoResponse>>> findNearBy(
            @Valid @DecimalMin("-90.0") @DecimalMax("90.0") @RequestParam("lat") Double lat,
            @Valid @DecimalMin("-180.0") @DecimalMax("180.0") @RequestParam("lng") Double lng,
            @Valid @DecimalMax("10000.0") @DecimalMin("100.0") @RequestParam(value = "range", defaultValue = "1000.0") Double range /*in meters*/
    ) throws AutoMapperException {
        /* https://docs.spring.io/spring-data/mongodb/docs/2.2.x/reference/html/#mongodb.repositories.queries.geo-spatial */
        GeoJsonPoint point = GeoJsonUtils.createPoint(lat, lng);
        List<ParkingStation> parkingStations = mongoTemplate.find(new Query(Criteria.where("geoLocation").near(point).maxDistance(range)).limit(10), ParkingStation.class);
        List<ParkingStationGeoResponse> parkingStationGeoResponses = autoMapper.convertList(parkingStations, ParkingStationGeoResponse.class).stream()
                .peek(x -> x.setDistance(GeoJsonUtils.distance(lat, x.getLatitude(), lng, x.getLongitude())))
                .peek(x -> x.setMetric("m"))
                .collect(Collectors.toList());
        return ResponseEntity.ok().body(BaseResponse.success(parkingStationGeoResponses));
    }

    @GetMapping("/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws AutoMapperException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatusResponse>> getStatus(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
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
}
