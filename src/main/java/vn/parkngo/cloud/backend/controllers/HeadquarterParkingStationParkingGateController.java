package vn.parkngo.cloud.backend.controllers;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationParkingGateController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;
    private @Autowired GridFsTemplate gridFsTemplate;
    private @Autowired SimpleGridFsService simpleGridFsService;

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> findParkingGates(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<ParkingGate> parkingGates = mongoTemplate.find(new Query(Criteria.where(KParkingGate.parkingStationId).is(parkingStationId)), ParkingGate.class);
        return ResponseEntity.ok(BaseResponse.success(parkingGates));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<ParkingGate>> getById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        ParkingGate parkingGate = mongoTemplate.findOne(new Query(Criteria.where(KParkingGate.id).is(parkingGateId).and(KParkingGate.parkingStationId).is(parkingStationId)), ParkingGate.class);
        if (isNull(parkingGate)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingGates(parkingGateId));
        return ResponseEntity.ok(BaseResponse.success(parkingGate));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> createManyParkingGates(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingGateRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        List<ParkingGate> parkingGates = bodies.getData().stream().map(body -> {
            ParkingGate gate = new ParkingGate();

            gate.setName(body.getName());
            gate.setParkingStationId(parkingStation.getId());
            gate.setParkingAreaId(body.getParkingAreaId());
            gate.setLat(body.getLat());
            gate.setLng(body.getLng());
            gate.setX(body.getX());
            gate.setY(body.getY());
            gate.setZ(body.getZ());

            gate.setCreatedAt(System.currentTimeMillis());
            return gate;
        }).collect(Collectors.toList());

        mongoTemplate.insertAll(parkingGates);
        return ResponseEntity.ok(BaseResponse.success(parkingGates));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gate")
    public ResponseEntity<BaseResponse<ParkingGate>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingGateRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        ParkingGate gate = new ParkingGate();

        gate.setName(body.getName());
        gate.setParkingStationId(parkingStation.getId());
        gate.setParkingAreaId(body.getParkingAreaId());
        gate.setLat(body.getLat());
        gate.setLng(body.getLng());
        gate.setX(body.getX());
        gate.setY(body.getY());
        gate.setZ(body.getZ());

        gate.setCreatedAt(System.currentTimeMillis());

        mongoTemplate.insert(gate);
        return ResponseEntity.ok(BaseResponse.success(gate));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<Integer>> updateManyParkingGates(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingGateRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingGate.class);
        for (UpdateParkingGateRequest body : bodies.getData()) {
            String parkingGateId = body.getId();
            Update update = UpdateParkingGate.builder()
                    .nameIfNotNull(body.getName())
                    .parkingAreaIdIfNotNull(body.getParkingAreaId())
                    .latIfNotNull(body.getLat())
                    .lngIfNotNull(body.getLng())
                    .xIfNotNull(body.getX())
                    .yIfNotNull(body.getY())
                    .zIfNotNull(body.getZ())
                    .build();
            bulkOps.updateOne(new Query(
                    Criteria.where(KParkingGate.id).is(parkingGateId).and(KParkingGate.parkingStationId).is(parkingStationId)
            ), update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody UpdateParkingGateRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        Update update = UpdateParkingGate.builder()
                .nameIfNotNull(body.getName())
                .parkingAreaIdIfNotNull(body.getParkingAreaId())
                .latIfNotNull(body.getLat())
                .lngIfNotNull(body.getLng())
                .xIfNotNull(body.getX())
                .yIfNotNull(body.getY())
                .zIfNotNull(body.getZ())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingGate.id).is(parkingGateId).and(KParkingGate.parkingStationId).is(parkingStationId)
        ), update, ParkingGate.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingGates(parkingGateId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/ids")
    public ResponseEntity<BaseResponse<Long>> deleteByIds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        DeleteResult deleteResult = mongoTemplate.remove(new Query(
                Criteria.where(KParkingGate.id).in(ids).and(KParkingGate.parkingStationId).is(parkingStationId)
        ), ParkingGate.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<TspParkingStationDevice> devices = mongoTemplate.find(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId).and(KTspParkingStationDevice.parking_gate_id).is(parkingGateId)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createManyDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<TspParkingStationDevice> devices = bodies.getData()
                .stream()
                .map(x -> {
                    TspParkingStationDevice device = new TspParkingStationDevice();
                    device.setName(x.getName());
                    device.setIp(x.getIp());
                    device.setPort(x.getPort());
                    device.setRtsp_url(x.getRtsp_url());
                    device.setImage_url(x.getImage_url());
                    device.setParking_station_id(parkingStationId);
                    device.setParking_gate_id(parkingGateId);
                    return device;
                })
                .collect(Collectors.toList());

        mongoTemplate.insertAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }
}
