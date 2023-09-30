package vn.parkngo.cloud.backend.controllers;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingGate;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UpdateParkingGate;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingGateRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateParkingGateRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingGateRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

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
    private SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> findAll(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingGate> parkingGates = simpleParkingGateRepository.findByParkingStationId(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingGates));
    }

    @GetMapping("/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<ParkingGate>> getById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingGateObjectId = ObjectIdUtils.force(parkingGateId);
        ParkingGate parkingGate = simpleParkingGateRepository.findByIdAndParkingStationId(parkingGateObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingGates(parkingGateId)));
        return ResponseEntity.ok(BaseResponse.success(parkingGate));
    }

    @PostMapping("/{parkingStationId}/parking-gates")
    public ResponseEntity<BaseResponse<List<ParkingGate>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingGateRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingGate> parkingGates = bodies.getData().stream().map(body -> {
            ParkingGate gate = new ParkingGate();

            gate.setName(body.getName());
            gate.setParkingStationId(parkingStation.getId());
            gate.setParkingAreaId(ObjectIdUtils.optional(body.getParkingAreaId()));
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
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingGateRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        ParkingGate gate = new ParkingGate();

        gate.setName(body.getName());
        gate.setParkingStationId(parkingStation.getId());
        gate.setParkingAreaId(ObjectIdUtils.optional(body.getParkingAreaId()));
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
    public ResponseEntity<BaseResponse<Integer>> updateMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingGateRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ParkingGate.class);
        for (UpdateParkingGateRequest body : bodies.getData()) {
            ObjectId parkingGateObjectId = ObjectIdUtils.force(body.getId());
            Update update = new Update();
            UpdateParkingGate.nameIfNotNull(update, body.getName());
            UpdateParkingGate.parkingAreaIdIfNotNull(update, ObjectIdUtils.force(body.getParkingAreaId()));
            UpdateParkingGate.latIfNotNull(update, body.getLat());
            UpdateParkingGate.lngIfNotNull(update, body.getLng());
            UpdateParkingGate.xIfNotNull(update, body.getX());
            UpdateParkingGate.yIfNotNull(update, body.getY());
            UpdateParkingGate.zIfNotNull(update, body.getZ());
            Query q = new Query(C.id(parkingGateObjectId).and(UpdateParkingGate.parkingStationId).is(parkingStationObjectId));
            bulkOps.updateOne(q, update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/parking-gates/{parkingGateId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody UpdateParkingGateRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingGateObjectId = ObjectIdUtils.force(parkingGateId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        Update update = new Update();
        UpdateParkingGate.nameIfNotNull(update, body.getName());
        UpdateParkingGate.parkingAreaIdIfNotNull(update, ObjectIdUtils.force(body.getParkingAreaId()));
        UpdateParkingGate.latIfNotNull(update, body.getLat());
        UpdateParkingGate.lngIfNotNull(update, body.getLng());
        UpdateParkingGate.xIfNotNull(update, body.getX());
        UpdateParkingGate.yIfNotNull(update, body.getY());
        UpdateParkingGate.zIfNotNull(update, body.getZ());

        Query q = new Query(C.id(parkingGateObjectId).and(UpdateParkingGate.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingGate.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingGates(parkingGateId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{parkingStationId}/parking-gates/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingGate> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId parkingGateObjectId = ObjectIdUtils.force(id);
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
