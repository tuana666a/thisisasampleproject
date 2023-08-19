package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingArea;
import vn.parkngo.cloud.backend.models.ParkingAreaCurrentNumVehicles;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QParkingArea;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingAreaCurrentNumVehiclesRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingAreaRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
    private AutoMapper autoMapper;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingAreaCurrentNumVehiclesRepository simpleParkingAreaCurrentNumVehiclesRepository;

    @GetMapping("/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> findAll(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingArea> parkingAreas = simpleParkingAreaRepository.findByParkingStationId(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingAreas));
    }

    @PostMapping("/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingAreaRequest> bodies
    ) throws AutoMapperException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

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
    ) throws AutoMapperException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingArea> parkingAreas = new LinkedList<>();
        for (UpdateParkingAreaRequest body : bodies.getData()) {
            ParkingArea area = new ParkingArea();

            area.setId(ObjectIdUtils.requireObjectId(body.getId()));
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
    public ResponseEntity<BaseResponse<ParkingArea>> updateOne(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingAreaRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.requireObjectId(parkingAreaId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        QParkingArea q = QParkingArea.parkingArea;

        ParkingArea area = simpleParkingAreaRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId).and(q.id.eq(parkingAreaObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        area.setId(ObjectIdUtils.requireObjectId(body.getId()));
        area.setName(body.getName());
        area.setParkingStationId(parkingStation.getId());

        area.setLat(body.getLat());
        area.setLng(body.getLng());
        area.setX(body.getX());
        area.setY(body.getY());
        area.setZ(body.getZ());

        area.setParkingVehicleType(body.getParkingVehicleType());

        ParkingArea saved = simpleParkingAreaRepository.save(area);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<ParkingAreaCurrentNumVehicles>> updateCurrentNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.requireObjectId(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));
        ParkingAreaCurrentNumVehicles currentNumVehicles = simpleParkingAreaCurrentNumVehiclesRepository.findById(parkingArea.getId()).orElse(new ParkingAreaCurrentNumVehicles(parkingArea.getId()));

        currentNumVehicles.setCurrentNumVehicles(body.getCurrentNumVehicles());
        currentNumVehicles.setCurrentNumPetrolCars(body.getCurrentNumPetrolCars());
        currentNumVehicles.setCurrentNumPetrolMotorbikes(body.getCurrentNumPetrolMotorbikes());
        currentNumVehicles.setCurrentNumElectricCars(body.getCurrentNumElectricCars());
        currentNumVehicles.setCurrentNumElectricMotorbikes(body.getCurrentNumElectricMotorbikes());
        currentNumVehicles.setCurrentNumBikes(body.getCurrentNumBikes());

        simpleParkingAreaCurrentNumVehiclesRepository.save(currentNumVehicles);
        return ResponseEntity.ok(BaseResponse.success(currentNumVehicles));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateMaxNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.requireObjectId(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        parkingArea.setMaxNumVehicles(body.getMaxNumVehicles());
        parkingArea.setMaxNumPetrolCars(body.getMaxNumPetrolCars());
        parkingArea.setMaxNumPetrolMotorbikes(body.getMaxNumPetrolMotorbikes());
        parkingArea.setMaxNumElectricCars(body.getMaxNumElectricCars());
        parkingArea.setMaxNumElectricMotorbikes(body.getMaxNumElectricMotorbikes());
        parkingArea.setMaxNumBikes(body.getMaxNumBikes());

        simpleParkingAreaRepository.save(parkingArea);
        return ResponseEntity.ok(BaseResponse.success(body.getMaxNumVehicles()));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/current-num-vehicles")
    public ResponseEntity<BaseResponse<ParkingAreaCurrentNumVehicles>> updateTspCurrentNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.requireObjectId(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));
        ParkingAreaCurrentNumVehicles currentNumVehicles = simpleParkingAreaCurrentNumVehiclesRepository.findById(parkingArea.getId()).orElse(new ParkingAreaCurrentNumVehicles(parkingArea.getId()));

        currentNumVehicles.setCurrentNumVehicles(body.getCurrent_num_vehicles());
        currentNumVehicles.setCurrentNumPetrolCars(body.getCurrent_num_petrol_cars());
        currentNumVehicles.setCurrentNumPetrolMotorbikes(body.getCurrent_num_petrol_motorbikes());
        currentNumVehicles.setCurrentNumElectricCars(body.getCurrent_num_electric_cars());
        currentNumVehicles.setCurrentNumElectricMotorbikes(body.getCurrent_num_electric_motorbikes());
        currentNumVehicles.setCurrentNumBikes(body.getCurrent_num_bikes());

        simpleParkingAreaCurrentNumVehiclesRepository.save(currentNumVehicles);
        return ResponseEntity.ok(BaseResponse.success(currentNumVehicles));
    }

    @PutMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspMaxNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.requireObjectId(parkingAreaId);
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaObjectId, parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        parkingArea.setMaxNumVehicles(body.getMax_num_vehicles());
        parkingArea.setMaxNumPetrolCars(body.getMax_num_petrol_cars());
        parkingArea.setMaxNumPetrolMotorbikes(body.getMax_num_petrol_motorbikes());
        parkingArea.setMaxNumElectricCars(body.getMax_num_electric_cars());
        parkingArea.setMaxNumElectricMotorbikes(body.getMax_num_electric_motorbikes());
        parkingArea.setMaxNumBikes(body.getMax_num_bikes());

        simpleParkingAreaRepository.save(parkingArea);
        return ResponseEntity.ok(BaseResponse.success(body.getMax_num_vehicles()));
    }

    @DeleteMapping("/{parkingStationId}/parking-areas/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingArea> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.requireObjectId(id);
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
