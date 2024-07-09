package vn.parkngo.cloud.backend.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.exceptions.TspLicenseActivatedException;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.KTspLicense;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspLicense;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.TspLicenseService;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationTspLicenseController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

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
