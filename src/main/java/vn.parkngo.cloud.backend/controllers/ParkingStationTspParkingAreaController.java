package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QTspParkingArea;
import vn.parkngo.cloud.backend.models.TspParkingArea;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateTspParkingAreaRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateTspParkingAreaRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspParkingAreaRepository;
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
public class ParkingStationTspParkingAreaController {
    @Autowired
    private SimpleTspParkingAreaRepository simpleTspParkingAreaRepository;

    @Autowired
    private AutoMapper autoMapper;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @GetMapping("/{parkingStationId}/tsp/parking-areas")
    public ResponseEntity<BaseResponse<List<TspParkingArea>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<TspParkingArea> areas = new LinkedList<>();
        simpleTspParkingAreaRepository
                .findAll(QTspParkingArea.tspParkingArea.parking_station_id.eq(parkingStationObjectId))
                .forEach(x -> areas.add(x));
        return ResponseEntity.ok(BaseResponse.success(areas));
    }

    @PostMapping("/{parkingStationId}/tsp/parking-areas")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateTspParkingAreaRequest> bodies
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<TspParkingArea> toBeSaved = new LinkedList<>();

        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            QTspParkingArea q = QTspParkingArea.tspParkingArea;
            TspParkingArea area = simpleTspParkingAreaRepository
                    .findOne(q.id.eq(body.getId()).and(q.parking_station_id.eq(parkingStationObjectId)))
                    .orElse(new TspParkingArea(body.getId()));
            area.setParking_station_id(parkingStation.getId());
            area.setAlias(body.getAlias());
            area.setMax_size(body.getMax_size());
            area.setCurrent_size(body.getCurrent_size());
            toBeSaved.add(area);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        simpleTspParkingAreaRepository.saveAll(toBeSaved);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PutMapping("/{parkingStationId}/tsp/parking-areas")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> updateMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateTspParkingAreaRequest> bodies
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        List<TspParkingArea> toBeSaved = new LinkedList<>();

        QTspParkingArea q = QTspParkingArea.tspParkingArea;
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                TspParkingArea parkingArea = simpleTspParkingAreaRepository
                        .findOne(q.parking_station_id.eq(parkingStationObjectId).and(q.alias.eq(body.getAlias())))
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingAreas(body.getAlias())));
                parkingArea.setCurrent_size(body.getCurrent_size());
                parkingArea.setMax_size(body.getMax_size());
                toBeSaved.add(parkingArea);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleTspParkingAreaRepository.saveAll(toBeSaved);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/{parkingStationId}/tsp/parking-areas/aliases")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByAreas(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("aliases") List<String> aliases
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<TspParkingArea> toBeDeleted = new LinkedList<>();

        QTspParkingArea q = QTspParkingArea.tspParkingArea;
        List<BaseResponse<?>> responses = aliases.stream().map(alias -> {
            try {
                TspParkingArea parkingArea = simpleTspParkingAreaRepository
                        .findOne(q.parking_station_id.eq(parkingStationObjectId).and(q.alias.eq(alias)))
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingAreas(alias)));
                toBeDeleted.add(parkingArea);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleTspParkingAreaRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
