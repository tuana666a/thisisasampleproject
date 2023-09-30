package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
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
import vn.parkngo.cloud.backend.repositories.SimpleParkingAreaCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingAreaRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.Q;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingAreaController {
    @Autowired
    private SimpleParkingAreaRepository simpleParkingAreaRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingAreaCurrentNumVehiclesRepository simpleParkingAreaCurrentNumVehiclesRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> findAll(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingArea> parkingAreas = simpleParkingAreaRepository.findByParkingStationId(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingAreas));
    }

    @PostMapping("/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingAreaRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingArea> parkingAreas = bodies.getData().stream().map(body -> {
            ParkingArea area = new ParkingArea();

            area.setName(body.getName());
            area.setParkingStationId(parkingStation.getId());

            area.setLat(body.getLat());
            area.setLng(body.getLng());
            area.setX(body.getX());
            area.setY(body.getY());
            area.setZ(body.getZ());

            area.setParkingVehicleType(body.getParkingVehicleType());

            area.setCreatedAt(System.currentTimeMillis());
            return area;
        }).collect(Collectors.toList());

        List<ParkingArea> saved = simpleParkingAreaRepository.saveAll(parkingAreas);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @PutMapping("/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> updateMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingAreaRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingArea> parkingAreas = new LinkedList<>();
        for (UpdateParkingAreaRequest body : bodies.getData()) {
            ParkingArea area = new ParkingArea();

            area.setId(ObjectIdUtils.force(body.getId()));
            area.setName(body.getName());
            area.setParkingStationId(parkingStation.getId());

            area.setLat(body.getLat());
            area.setLng(body.getLng());
            area.setX(body.getX());
            area.setY(body.getY());
            area.setZ(body.getZ());

            area.setParkingVehicleType(body.getParkingVehicleType());
            parkingAreas.add(area);
        }

        List<ParkingArea> saved = simpleParkingAreaRepository.saveAll(parkingAreas);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingAreaRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);

        Update update = new Update();
        UpdateParkingArea.nameIfNotNull(update, body.getName());
        UpdateParkingArea.latIfNotNull(update, body.getLat());
        UpdateParkingArea.lngIfNotNull(update, body.getLng());
        UpdateParkingArea.xIfNotNull(update, body.getX());
        UpdateParkingArea.yIfNotNull(update, body.getY());
        UpdateParkingArea.zIfNotNull(update, body.getZ());
        UpdateParkingArea.parkingVehicleTypeIfNotNull(update, body.getParkingVehicleType());

        Query q = new Query(C.id(parkingAreaObjectId).and(UpdateParkingArea.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = new Update();
        UpdateParkingAreaCurrentNumVehicles.currentNumVehiclesIfNotNull(update, body.getCurrentNumVehicles());
        UpdateParkingAreaCurrentNumVehicles.currentNumPetrolCarsIfNotNull(update, body.getCurrentNumPetrolCars());
        UpdateParkingAreaCurrentNumVehicles.currentNumPetrolMotorbikesIfNotNull(update, body.getCurrentNumPetrolMotorbikes());
        UpdateParkingAreaCurrentNumVehicles.currentNumElectricCarsIfNotNull(update, body.getCurrentNumElectricCars());
        UpdateParkingAreaCurrentNumVehicles.currentNumElectricMotorbikesIfNotNull(update, body.getCurrentNumElectricMotorbikes());
        UpdateParkingAreaCurrentNumVehicles.currentNumBikesIfNotNull(update, body.getCurrentNumBikes());

        mongoTemplate.upsert(Q.id(parkingAreaObjectId), update, ParkingAreaCurrentNumVehicles.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);

        Update update = new Update();
        UpdateParkingArea.maxNumVehiclesIfNotNull(update, body.getMaxNumVehicles());
        UpdateParkingArea.maxNumPetrolCarsIfNotNull(update, body.getMaxNumPetrolCars());
        UpdateParkingArea.maxNumPetrolMotorbikesIfNotNull(update, body.getMaxNumPetrolMotorbikes());
        UpdateParkingArea.maxNumElectricCarsIfNotNull(update, body.getMaxNumElectricCars());
        UpdateParkingArea.maxNumElectricMotorbikesIfNotNull(update, body.getMaxNumElectricMotorbikes());
        UpdateParkingArea.maxNumBikesIfNotNull(update, body.getMaxNumBikes());

        Query q = new Query(C.id(parkingAreaObjectId).and(UpdateParkingArea.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(body.getMaxNumVehicles()));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = new Update();
        UpdateParkingAreaCurrentNumVehicles.currentNumVehiclesIfNotNull(update, body.getCurrent_num_vehicles());
        UpdateParkingAreaCurrentNumVehicles.currentNumPetrolCarsIfNotNull(update, body.getCurrent_num_petrol_cars());
        UpdateParkingAreaCurrentNumVehicles.currentNumPetrolMotorbikesIfNotNull(update, body.getCurrent_num_petrol_motorbikes());
        UpdateParkingAreaCurrentNumVehicles.currentNumElectricCarsIfNotNull(update, body.getCurrent_num_electric_cars());
        UpdateParkingAreaCurrentNumVehicles.currentNumElectricMotorbikesIfNotNull(update, body.getCurrent_num_electric_motorbikes());
        UpdateParkingAreaCurrentNumVehicles.currentNumBikesIfNotNull(update, body.getCurrent_num_bikes());

        mongoTemplate.upsert(Q.id(parkingAreaObjectId), update, ParkingAreaCurrentNumVehicles.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = new Update();
        UpdateParkingArea.maxNumVehiclesIfNotNull(update, body.getMax_num_vehicles());
        UpdateParkingArea.maxNumPetrolCarsIfNotNull(update, body.getMax_num_petrol_cars());
        UpdateParkingArea.maxNumPetrolMotorbikesIfNotNull(update, body.getMax_num_petrol_motorbikes());
        UpdateParkingArea.maxNumElectricCarsIfNotNull(update, body.getMax_num_electric_cars());
        UpdateParkingArea.maxNumElectricMotorbikesIfNotNull(update, body.getMax_num_electric_motorbikes());
        UpdateParkingArea.maxNumBikesIfNotNull(update, body.getMax_num_bikes());

        Query q = new Query(C.id(parkingAreaObjectId).and(UpdateParkingArea.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{parkingStationId}/parking-areas/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ObjectId> objectIds = new LinkedList<>();
        for (String id : ids) {
            objectIds.add(ObjectIdUtils.force(id));
        }
        List<ParkingArea> parkingAreas = new LinkedList<>();
        for (ParkingArea p : simpleParkingAreaRepository.findAll(QParkingArea.parkingArea.id.in(objectIds).and(QParkingArea.parkingArea.parkingStationId.eq(parkingStationObjectId)))) {
            parkingAreas.add(p);
        }
        simpleParkingAreaRepository.deleteAll(parkingAreas);
        return ResponseEntity.ok(BaseResponse.success());
    }

}
