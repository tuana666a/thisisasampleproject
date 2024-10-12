package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.UpdateResult;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
import vn.parkngo.cloud.backend.repositories.SimpleParkingAreaRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationParkingAreaController {
    @Autowired
    private SimpleParkingAreaRepository simpleParkingAreaRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/parking-stations/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> findAll(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {

        List<ParkingArea> parkingAreas = simpleParkingAreaRepository.findByParkingStationId(parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(parkingAreas));
    }

    @PostMapping("/parking-stations/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingAreaRequest> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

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

    @PutMapping("/parking-stations/{parkingStationId}/parking-areas")
    public ResponseEntity<BaseResponse<List<ParkingArea>>> updateMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateParkingAreaRequest> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

        List<ParkingArea> parkingAreas = new LinkedList<>();
        for (UpdateParkingAreaRequest body : bodies.getData()) {
            ParkingArea area = new ParkingArea();

            area.setId(body.getId());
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

    @PutMapping("/parking-stations/{parkingStationId}/parking-areas/{parkingAreaId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingAreaRequest body
    ) throws SafeException {
        Update update = UpdateParkingArea.builder()
                .nameIfNotNull(body.getName())
                .latIfNotNull(body.getLat())
                .lngIfNotNull(body.getLng())
                .xIfNotNull(body.getX())
                .yIfNotNull(body.getY())
                .zIfNotNull(body.getZ())
                .parkingVehicleTypeIfNotNull(body.getParkingVehicleType())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingArea.id).is(parkingAreaId).and(KParkingArea.parkingStationId).is(parkingStationId)
        ), update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-areas/{parkingAreaId}/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = UpdateParkingArea.builder()
                .currentNumVehiclesIfNotNull(body.getCurrentNumVehicles())
                .currentNumPetrolCarsIfNotNull(body.getCurrentNumPetrolCars())
                .currentNumPetrolMotorbikesIfNotNull(body.getCurrentNumPetrolMotorbikes())
                .currentNumElectricCarsIfNotNull(body.getCurrentNumElectricCars())
                .currentNumElectricMotorbikesIfNotNull(body.getCurrentNumElectricMotorbikes())
                .currentNumBikesIfNotNull(body.getCurrentNumBikes())
                .build();

        mongoTemplate.upsert(new Query(Criteria.where(KParkingArea.id).is(parkingAreaId)), update, ParkingArea.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-areas/{parkingAreaId}/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody UpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {

        Update update = UpdateParkingArea.builder()
                .maxNumVehiclesIfNotNull(body.getMaxNumVehicles())
                .maxNumPetrolCarsIfNotNull(body.getMaxNumPetrolCars())
                .maxNumPetrolMotorbikesIfNotNull(body.getMaxNumPetrolMotorbikes())
                .maxNumElectricCarsIfNotNull(body.getMaxNumElectricCars())
                .maxNumElectricMotorbikesIfNotNull(body.getMaxNumElectricMotorbikes())
                .maxNumBikesIfNotNull(body.getMaxNumBikes())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingArea.id).is(parkingAreaId).and(KParkingArea.parkingStationId).is(parkingStationId)
        ), update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(body.getMaxNumVehicles()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/current-num-vehicles")
    public ResponseEntity<BaseResponse<?>> updateTspCurrentNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationCurrentNumVehiclesRequest body
    ) throws SafeException {
        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = UpdateParkingArea.builder()
                .currentNumVehiclesIfNotNull(body.getCurrent_num_vehicles())
                .currentNumPetrolCarsIfNotNull(body.getCurrent_num_petrol_cars())
                .currentNumPetrolMotorbikesIfNotNull(body.getCurrent_num_petrol_motorbikes())
                .currentNumElectricCarsIfNotNull(body.getCurrent_num_electric_cars())
                .currentNumElectricMotorbikesIfNotNull(body.getCurrent_num_electric_motorbikes())
                .currentNumBikesIfNotNull(body.getCurrent_num_bikes())
                .build();

        mongoTemplate.upsert(new Query(Criteria.where(KParkingArea.id).is(parkingAreaId)), update, ParkingArea.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/parking-stations/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/max-num-vehicles")
    public ResponseEntity<BaseResponse<Long>> updateTspMaxNumVehicles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody TspUpdateParkingStationMaxNumVehiclesRequest body
    ) throws SafeException {


        ParkingArea parkingArea = simpleParkingAreaRepository.findByIdAndParkingStationId(parkingAreaId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingAreas(parkingAreaId)));

        Update update = UpdateParkingArea.builder()
                .maxNumVehiclesIfNotNull(body.getMax_num_vehicles())
                .maxNumPetrolCarsIfNotNull(body.getMax_num_petrol_cars())
                .maxNumPetrolMotorbikesIfNotNull(body.getMax_num_petrol_motorbikes())
                .maxNumElectricCarsIfNotNull(body.getMax_num_electric_cars())
                .maxNumElectricMotorbikesIfNotNull(body.getMax_num_electric_motorbikes())
                .maxNumBikesIfNotNull(body.getMax_num_bikes())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingArea.id).is(parkingAreaId).and(KParkingArea.parkingStationId).is(parkingStationId)
        ), update, ParkingArea.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingAreas(parkingAreaId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/parking-areas/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        List<ParkingArea> parkingAreas = mongoTemplate.find(new Query(
                Criteria.where(KParkingArea.id).in(ids).and(KParkingArea.parkingStationId).is(parkingStationId)
        ), ParkingArea.class);
        simpleParkingAreaRepository.deleteAll(parkingAreas);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/parking-stations/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId
    ) throws SafeException {
        List<TspParkingStationDevice> devices = mongoTemplate.find(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId).and(KTspParkingStationDevice.parking_area_id).is(parkingAreaId)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/parking-stations/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createManyDevices(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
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
                    device.setParking_area_id(parkingAreaId);
                    return device;
                })
                .collect(Collectors.toList());

        mongoTemplate.insertAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }
}
