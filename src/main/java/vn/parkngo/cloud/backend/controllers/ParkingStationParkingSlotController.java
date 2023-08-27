package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingSlotStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingSlot;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingSlotRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingSlotRepository;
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
public class ParkingStationParkingSlotController {
    @Autowired
    private SimpleParkingSlotRepository simpleParkingSlotRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @GetMapping("/{parkingStationId}/parking-slots")
    public ResponseEntity<BaseResponse<List<ParkingSlot>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingSlot> parkingSlots = simpleParkingSlotRepository.findByParkingStationId(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingSlots));
    }

    @PostMapping("/{parkingStationId}/parking-slots")
    public ResponseEntity<BaseResponse<List<?>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingSlotRequest> bodies
    ) throws SafeException, AutoMapperException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        List<ParkingSlot> parkingSlots = bodies.getData().stream().map(body -> {
            // TODO: check exists parking slot
            ParkingSlot slot = new ParkingSlot();

            slot.setParkingStationId(parkingStation.getId());

            slot.setLat(body.getLat());
            slot.setLng(body.getLng());
            slot.setX(body.getX());
            slot.setY(body.getY());
            slot.setZ(body.getZ());
            slot.setArea(body.getArea());

            slot.setParkingVehicleType(body.getParkingVehicleType());
            slot.setStatus(ParkingSlotStatus.FREE);

            slot.setCreatedAt(System.currentTimeMillis());
            return slot;
        }).collect(Collectors.toList());

        parkingSlots = simpleParkingSlotRepository.saveAll(parkingSlots);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @DeleteMapping("/{parkingStationId}/parking-slots/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingSlot> toBeDeleted = new LinkedList<>();

        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId parkingSlotObjectId = ObjectIdUtils.requireObjectId(id);
                ParkingSlot slot = simpleParkingSlotRepository.findByIdAndParkingStationId(parkingSlotObjectId, parkingStationObjectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingSlots(id)));
                toBeDeleted.add(slot);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingSlotRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

}
