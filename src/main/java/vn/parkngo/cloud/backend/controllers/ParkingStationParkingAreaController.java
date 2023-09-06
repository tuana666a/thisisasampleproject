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
import vn.parkngo.cloud.backend.utils.CCriteria;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.QQuery;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingArea> parkingAreas = simpleParkingAreaRepository.findByParkingStationId(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingAreas));
    }

    @PostMapping("/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingAreaRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);

        Update update = new Update();
        if (body.getName() != null) update.set(UParkingArea.name, body.getName());
        if (body.getLat() != null) update.set(UParkingArea.lat, body.getLat());
        if (body.getLng() != null) update.set(UParkingArea.lng, body.getLng());
        if (body.getX() != null) update.set(UParkingArea.x, body.getX());
        if (body.getY() != null) update.set(UParkingArea.y, body.getY());
        if (body.getZ() != null) update.set(UParkingArea.z, body.getZ());
        if (body.getParkingVehicleType() != null) update.set(UParkingArea.parkingVehicleType, body.getParkingVehicleType());

        Query q = new Query(CCriteria.idIs(parkingAreaObjectId).and(UParkingArea.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = new Update();
        if (body.getCurrentNumVehicles() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumVehicles, body.getCurrentNumVehicles());
        if (body.getCurrentNumPetrolCars() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumPetrolCars, body.getCurrentNumPetrolCars());
        if (body.getCurrentNumPetrolMotorbikes() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumPetrolMotorbikes, body.getCurrentNumPetrolMotorbikes());
        if (body.getCurrentNumElectricCars() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumElectricCars, body.getCurrentNumElectricCars());
        if (body.getCurrentNumElectricMotorbikes() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumElectricMotorbikes, body.getCurrentNumElectricMotorbikes());
        if (body.getCurrentNumBikes() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumBikes, body.getCurrentNumBikes());

        mongoTemplate.upsert(QQuery.idIs(parkingAreaObjectId), update, ParkingAreaCurrentNumVehicles.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateMaxNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);

        Update update = new Update();
        if (body.getMaxNumVehicles() != null) update.set(UParkingArea.maxNumVehicles, body.getMaxNumVehicles());
        if (body.getMaxNumPetrolCars() != null) update.set(UParkingArea.maxNumPetrolCars, body.getMaxNumPetrolCars());
        if (body.getMaxNumPetrolMotorbikes() != null) update.set(UParkingArea.maxNumPetrolMotorbikes, body.getMaxNumPetrolMotorbikes());
        if (body.getMaxNumElectricCars() != null) update.set(UParkingArea.maxNumElectricCars, body.getMaxNumElectricCars());
        if (body.getMaxNumElectricMotorbikes() != null) update.set(UParkingArea.maxNumElectricMotorbikes, body.getMaxNumElectricMotorbikes());
        if (body.getMaxNumBikes() != null) update.set(UParkingArea.maxNumBikes, body.getMaxNumBikes());

        Query q = new Query(CCriteria.idIs(parkingAreaObjectId).and(UParkingArea.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(body.getMaxNumVehicles()));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = new Update();
        if (body.getCurrent_num_vehicles() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumVehicles, body.getCurrent_num_vehicles());
        if (body.getCurrent_num_petrol_cars() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumPetrolCars, body.getCurrent_num_petrol_cars());
        if (body.getCurrent_num_petrol_motorbikes() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumPetrolMotorbikes, body.getCurrent_num_petrol_motorbikes());
        if (body.getCurrent_num_electric_cars() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumElectricCars, body.getCurrent_num_electric_cars());
        if (body.getCurrent_num_electric_motorbikes() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumElectricMotorbikes, body.getCurrent_num_electric_motorbikes());
        if (body.getCurrent_num_bikes() != null) update.set(UParkingAreaCurrentNumVehicles.currentNumBikes, body.getCurrent_num_bikes());

        mongoTemplate.upsert(QQuery.idIs(parkingAreaObjectId), update, ParkingAreaCurrentNumVehicles.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspMaxNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.force(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = new Update();
        if (body.getMax_num_vehicles() != null) update.set(UParkingArea.maxNumVehicles, body.getMax_num_vehicles());
        if (body.getMax_num_petrol_cars() != null) update.set(UParkingArea.maxNumPetrolCars, body.getMax_num_petrol_cars());
        if (body.getMax_num_petrol_motorbikes() != null) update.set(UParkingArea.maxNumPetrolMotorbikes, body.getMax_num_petrol_motorbikes());
        if (body.getMax_num_electric_cars() != null) update.set(UParkingArea.maxNumElectricCars, body.getMax_num_electric_cars());
        if (body.getMax_num_electric_motorbikes() != null) update.set(UParkingArea.maxNumElectricMotorbikes, body.getMax_num_electric_motorbikes());
        if (body.getMax_num_bikes() != null) update.set(UParkingArea.maxNumBikes, body.getMax_num_bikes());

        Query q = new Query(CCriteria.idIs(parkingAreaObjectId).and(UParkingArea.parkingStationId).is(parkingStationObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{parkingStationId}/parking-areas/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingArea> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.force(id);
                ParkingArea area = simpleParkingAreaRepository.findByIdAndParkingStationId(objectId, parkingStationObjectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(id)));
                toBeDeleted.add(area);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingAreaRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

}
