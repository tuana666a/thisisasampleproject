package vn.parkngo.cloud.backend.controllers;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.UpdateResult;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingGateRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationParkingGateController {
    @Autowired
    private SimpleParkingGateRepository simpleParkingGateRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> findAll(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {

        List<ParkingGate> parkingGates = simpleParkingGateRepository.findByParkingStationId(parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(parkingGates));
    }

    @GetMapping("/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<ParkingGate>> getById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        ParkingGate parkingGate = simpleParkingGateRepository.findByIdAndParkingStationId(parkingGateId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingGates(parkingGateId)));
        return ResponseEntity.ok(BaseResponse.success(parkingGate));
    }

    @PostMapping("/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingGateRequest> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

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

        List<ParkingGate> saved = simpleParkingGateRepository.saveAll(parkingGates);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @PostMapping("/parking-stations/{parkingStationId}/parking-gate")
    public ResponseEntity<BaseResponse<ParkingGate>> createOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingGateRequest body
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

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

        ParkingGate saved = simpleParkingGateRepository.save(gate);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<Integer>> updateMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingGateRequest> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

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

    @PutMapping("/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody UpdateParkingGateRequest body
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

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

    @DeleteMapping("/parking-stations/{parkingStationId}/parking-gates/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {

        List<ParkingGate> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ParkingGate gate = simpleParkingGateRepository.findByIdAndParkingStationId(id, parkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingGates(id)));
                toBeDeleted.add(gate);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingGateRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        List<TspParkingStationDevice> devices = mongoTemplate.find(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId).and(KTspParkingStationDevice.parking_gate_id).is(parkingGateId)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/parking-stations/{parkingStationId}/parking-gates/{parkingGateId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createManyDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().parkingStations(parkingStationId));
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
