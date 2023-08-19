package vn.parkngo.cloud.backend.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.TspLicenseActivatedException;
import vn.parkngo.cloud.backend.payloads.ActivateTspLicenseRequest;
import vn.parkngo.cloud.backend.payloads.ActivateTspLicenseResponse;
import vn.parkngo.cloud.backend.payloads.CreateTspLicenseRequest;
import vn.parkngo.cloud.backend.services.TspLicenseService;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QTspLicense;
import vn.parkngo.cloud.backend.models.TspLicense;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspLicenseRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import com.tuana9a.merij.QueryExecutor;
import com.tuana9a.merij.exceptions.MerijException;
import com.tuana9a.merij.requests.CriteriaRequest;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationTspLicenseController {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleTspLicenseRepository simpleTspLicenseRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private TspLicenseService tspLicenseService;

    @Autowired
    private AutoMapper autoMapper;

    @PostMapping("/{parkingStationId}/tsp-licenses")
    public ResponseEntity<BaseResponse<List<TspLicense>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateTspLicenseRequest> bodies
    ) throws SafeException, MerijException, AutoMapperException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        List<TspLicense> tspLicenses = bodies.getData().stream().map(body -> {
            TspLicense l = new TspLicense();
            l.setId(UUID.randomUUID().toString());
            l.setAlgorithm("HS256");
            l.setParking_station_id(parkingStationObjectId);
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
        simpleTspLicenseRepository.saveAll(tspLicenses);
        return ResponseEntity.ok(BaseResponse.success(tspLicenses));
    }

    @GetMapping("/{parkingStationId}/tsp-licenses")
    public ResponseEntity<BaseResponse<List<TspLicense>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, MerijException, AutoMapperException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<TspLicense> tspLicenses = new QueryExecutor<>(TspLicense.class)
                .queries(queries)
                .dropKey("parking_station_id")
                .and(CriteriaRequest.from("parking_station_id", "==", parkingStationObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(tspLicenses));
    }

    @PutMapping("/{parkingStationId}/tsp-licenses/{tspLicenseId}/activate")
    public ResponseEntity<BaseResponse<ActivateTspLicenseResponse>> activate(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("tspLicenseId") String tspLicenseId,
            @Valid @RequestBody ActivateTspLicenseRequest body
    ) throws AutoMapperException, SafeException, JsonProcessingException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        QTspLicense q = QTspLicense.tspLicense;
        TspLicense tspLicense = simpleTspLicenseRepository.findOne(q.parking_station_id.eq(parkingStationObjectId).and(q.id.eq(tspLicenseId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspLicenses(tspLicenseId)));
        if (tspLicense.getToken() != null && !tspLicense.getToken().isEmpty()) {
            throw new TspLicenseActivatedException(NS.create().parkingStations(parkingStationId).tspLicenses(tspLicenseId).build());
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
        String token = tspLicenseService.activate(tspLicense);
        tspLicense.setToken(token);
        simpleTspLicenseRepository.save(tspLicense);

        ActivateTspLicenseResponse response = new ActivateTspLicenseResponse();
        response.setToken(token);
        response.setSecret(tspLicense.getSecret());
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PutMapping("/{parkingStationId}/tsp-licenses/{tspLicenseId}/re-activate")
    public ResponseEntity<BaseResponse<ActivateTspLicenseResponse>> reActivate(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("tspLicenseId") String tspLicenseId,
            @Valid @RequestBody ActivateTspLicenseRequest body
    ) throws AutoMapperException, SafeException, JsonProcessingException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        QTspLicense q = QTspLicense.tspLicense;
        TspLicense tspLicense = simpleTspLicenseRepository.findOne(q.parking_station_id.eq(parkingStationObjectId).and(q.id.eq(tspLicenseId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspLicenses(tspLicenseId)));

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
        String token = tspLicenseService.activate(tspLicense);
        tspLicense.setToken(token);
        simpleTspLicenseRepository.save(tspLicense);

        ActivateTspLicenseResponse response = new ActivateTspLicenseResponse();
        response.setToken(token);
        response.setSecret(tspLicense.getSecret());
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/{parkingStationId}/tsp-licenses/{tspLicenseId}/token")
    public ResponseEntity<BaseResponse<String>> getToken(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("tspLicenseId") String tspLicenseId
    ) throws AutoMapperException, SafeException, JsonProcessingException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        QTspLicense q = QTspLicense.tspLicense;
        TspLicense tspLicense = simpleTspLicenseRepository.findOne(q.parking_station_id.eq(parkingStationObjectId).and(q.id.eq(tspLicenseId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspLicenses(tspLicenseId)));
        String token = tspLicense.getToken();

        return ResponseEntity.ok(BaseResponse.success(token));
    }
}
