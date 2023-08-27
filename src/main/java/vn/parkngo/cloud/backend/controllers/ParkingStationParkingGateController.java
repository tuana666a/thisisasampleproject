package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingGate;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QParkingGate;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingGateRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateParkingGateRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingGateRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingGateController {
    @Autowired
    private SimpleParkingGateRepository simpleParkingGateRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @GetMapping("/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> findAll(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingGate> parkingGates = simpleParkingGateRepository.findByParkingStationId(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingGates));
    }

    @GetMapping("/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<ParkingGate>> getById(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingGateObjectId = ObjectIdUtils.requireObjectId(parkingGateId);
        ParkingGate parkingGate = simpleParkingGateRepository.findByIdAndParkingStationId(parkingGateObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingGates(parkingGateId)));
        return ResponseEntity.ok(BaseResponse.success(parkingGate));
    }

    @PostMapping("/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingGateRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingGate> parkingGates = bodies.getData().stream().map(body -> {
            ParkingGate gate = new ParkingGate();

            gate.setName(body.getName());
            gate.setParkingStationId(parkingStation.getId());
            gate.setParkingAreaId(ObjectIdUtils.optionalObjectId(body.getParkingAreaId()));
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

    @PostMapping("/{parkingStationId}/parking-gate")
    public ResponseEntity<BaseResponse<ParkingGate>> createOne(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingGateRequest body
    ) throws AutoMapperException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        ParkingGate gate = new ParkingGate();

        gate.setName(body.getName());
        gate.setParkingStationId(parkingStation.getId());
        gate.setParkingAreaId(ObjectIdUtils.optionalObjectId(body.getParkingAreaId()));
        gate.setLat(body.getLat());
        gate.setLng(body.getLng());
        gate.setX(body.getX());
        gate.setY(body.getY());
        gate.setZ(body.getZ());

        gate.setCreatedAt(System.currentTimeMillis());

        ParkingGate saved = simpleParkingGateRepository.save(gate);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @PutMapping("/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> updateMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingGateRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingGate> parkingGates = new LinkedList<>();
        for (UpdateParkingGateRequest body : bodies.getData()) {
            ParkingGate gate = new ParkingGate();
            gate.setId(ObjectIdUtils.requireObjectId(body.getId()));
            gate.setName(body.getName());
            gate.setParkingStationId(parkingStation.getId());
            gate.setParkingAreaId(ObjectIdUtils.optionalObjectId(body.getParkingAreaId()));
            gate.setLat(body.getLat());
            gate.setLng(body.getLng());
            gate.setX(body.getX());
            gate.setY(body.getY());
            gate.setZ(body.getZ());
            parkingGates.add(gate);
        }

        List<ParkingGate> saved = simpleParkingGateRepository.saveAll(parkingGates);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @PutMapping("/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<ParkingGate>> updateOne(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody UpdateParkingGateRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingGateObjectId = ObjectIdUtils.requireObjectId(parkingGateId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        QParkingGate q = QParkingGate.parkingGate;
        ParkingGate gate = simpleParkingGateRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingGateObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingGates(parkingGateId)));
        gate.setName(body.getName());
        gate.setParkingStationId(parkingStation.getId());
        gate.setParkingAreaId(ObjectIdUtils.optionalObjectId(body.getParkingAreaId()));
        gate.setLat(body.getLat());
        gate.setLng(body.getLng());
        gate.setX(body.getX());
        gate.setY(body.getY());
        gate.setZ(body.getZ());

        ParkingGate saved = simpleParkingGateRepository.save(gate);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @DeleteMapping("/{parkingStationId}/parking-gates/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingGate> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId parkingGateObjectId = ObjectIdUtils.requireObjectId(id);
                ParkingGate gate = simpleParkingGateRepository.findByIdAndParkingStationId(parkingGateObjectId, parkingStationObjectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingGates(id)));
                toBeDeleted.add(gate);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingGateRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
