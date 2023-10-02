package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ParkingStationCurrentStatusResponse;
import vn.parkngo.cloud.backend.payloads.ParkingStationGeoResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumParkingCardsRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationDeviceStatusRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.utils.GeoJsonUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;
import java.util.stream.Collectors;

@RestController()
@Validated
@RequestMapping("/api/public/parking-stations")
public class PublicParkingStationController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleParkingStationCurrentNumVehiclesRepository simpleParkingStationCurrentNumVehiclesRepository;

    @Autowired
    private SimpleParkingStationDeviceStatusRepository simpleParkingStationDeviceStatusRepository;

    @Autowired
    private SimpleParkingStationCurrentNumParkingCardsRepository simpleParkingStationCurrentNumParkingCardsRepository;
    private @Autowired Config config;
    private @Autowired ParkingStationService parkingStationService;

    @GetMapping()
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(0) @Max(40) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) {
        Opts opts = new Opts();
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<ParkingStation> parkingStations = mongoTemplate.find(query, ParkingStation.class);
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @GetMapping("/nearby")
    public ResponseEntity<BaseResponse<List<ParkingStationGeoResponse>>> findNearBy(
            @Valid @DecimalMin("-90.0") @DecimalMax("90.0") @RequestParam("lat") Double lat,
            @Valid @DecimalMin("-180.0") @DecimalMax("180.0") @RequestParam("lng") Double lng,
            @Valid @DecimalMax("10000.0") @DecimalMin("100.0") @RequestParam(value = "range", defaultValue = "1000.0") Double maxDistance /*in meters*/,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(0) @Max(40) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) {
        /* https://docs.spring.io/spring-data/mongodb/docs/2.2.x/reference/html/#mongodb.repositories.queries.geo-spatial */
        GeoJsonPoint point = GeoJsonUtils.createPoint(lat, lng);
        Opts opts = new Opts();
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        criteria.and("geoLocation").near(point).maxDistance(maxDistance);
        List<ParkingStation> parkingStations = mongoTemplate.find(new Query(criteria).with(sort).with(pageable), ParkingStation.class);
        List<ParkingStationGeoResponse> parkingStationGeoResponses = parkingStations
                .stream()
                .map(x -> {
                    ParkingStationGeoResponse out = new ParkingStationGeoResponse();
                    BeanUtils.copyProperties(x, out);
                    return out;
                })
                .peek(x -> x.setDistance(GeoJsonUtils.distance(lat, x.getLatitude(), lng, x.getLongitude())))
                .peek(x -> x.setMetric("m"))
                .collect(Collectors.toList());
        return ResponseEntity.ok().body(BaseResponse.success(parkingStationGeoResponses));
    }

    @GetMapping("/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> getById(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatusResponse>> getStatus(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStationCurrentStatusResponse currentStatusResponse = parkingStationService.getCurrentStatusById(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }
}
