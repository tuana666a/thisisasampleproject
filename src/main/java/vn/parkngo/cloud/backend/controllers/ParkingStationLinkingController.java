package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.ExistedException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingStationLinkingRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationLinkingController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private ParkingStationService parkingStationService;

    @Autowired
    private SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;

    @Autowired
    private IAutoMapper autoMapper;


    @GetMapping("/{parkingStationId}/linkings")
    public ResponseEntity<BaseResponse<List<ParkingStationLinking>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingStationLinking> linkings = simpleParkingStationLinkingRepository.findById1(parkingStationObjectId);
        linkings.addAll(simpleParkingStationLinkingRepository.findById2(parkingStationObjectId));
        return ResponseEntity.ok(BaseResponse.success(linkings));
    }

    @GetMapping("/{parkingStationId}/linkings/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> findLinkedParkingStations(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingStation> parkingStations = parkingStationService.findLinkingParkingStations(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @DeleteMapping("/{parkingStationId}/linkings/{linkingId}")
    public ResponseEntity<BaseResponse<ParkingStationLinking>> deleteOne(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("linkingId") String linkingId
    ) throws SafeException {
        ObjectId id = ObjectIdUtils.requireObjectId(linkingId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStationLinking linking = simpleParkingStationLinkingRepository.findByIdAndId1(id, parkingStationObjectId)
                .orElseGet(() -> simpleParkingStationLinkingRepository.findByIdAndId2(id, parkingStationObjectId).orElse(null));
        if (linking == null) throw new NotFoundException(NS.create().parkingStations().links(linkingId));

        simpleParkingStationLinkingRepository.deleteById(id);
        return ResponseEntity.ok(BaseResponse.success(linking));
    }

    @DeleteMapping("/{parkingStationId}/linkings/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingStationLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(linkingId -> {
            try {
                ObjectId linkingObjectId = ObjectIdUtils.requireObjectId(linkingId);
                ParkingStationLinking linking = simpleParkingStationLinkingRepository.findByIdAndId1(linkingObjectId, parkingStationObjectId)
                        .orElse(simpleParkingStationLinkingRepository.findByIdAndId2(linkingObjectId, parkingStationObjectId)
                                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations().links(linkingId))));
                linkingsToDelete.add(linking);
                return (BaseResponse.success());
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingStationLinkingRepository.deleteAll(linkingsToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/{parkingStationId}/linkings/parking-stations/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByOtherParkingStationIds(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingStationLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(otherParkingStationId -> {
            try {
                ObjectId otherParkingStationObjectId = ObjectIdUtils.requireObjectId(otherParkingStationId);
                ParkingStationLinking linking1 = simpleParkingStationLinkingRepository.findById1AndId2(otherParkingStationObjectId, parkingStationObjectId).orElse(null);
                ParkingStationLinking linking2 = simpleParkingStationLinkingRepository.findById1AndId2(otherParkingStationObjectId, parkingStationObjectId).orElse(null);
                if (linking1 == null && linking2 == null) {
                    throw new NotFoundException(NS.create().parkingStations(parkingStationId).links().parkingStations(otherParkingStationId));
                }
                if (linking1 != null) linkingsToDelete.add(linking1);
                if (linking2 != null) linkingsToDelete.add(linking2);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleParkingStationLinkingRepository.deleteAll(linkingsToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/linkings")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateParkingStationLinkingRequest> bodies
    ) throws SafeException {
        List<ParkingStationLinking> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String id1 = body.getId1();
                String id2 = body.getId2();
                ObjectId objectId1 = ObjectIdUtils.requireObjectId(id1);
                ObjectId objectId2 = ObjectIdUtils.requireObjectId(id2);

                simpleParkingStationRepository.findById(objectId1).orElseThrow(() -> new NotFoundException(NS.create().parkingStations(id1)));
                simpleParkingStationRepository.findById(objectId2).orElseThrow(() -> new NotFoundException(NS.create().parkingStations(id2)));

                if (parkingStationService.isLinking(objectId1, objectId2)) {
                    throw new ExistedException(NS.create().parkingStations(id1).links().parkingStations(id2));
                }

                ParkingStationLinking linking = new ParkingStationLinking();
                linking.setId1(objectId1);
                linking.setId2(objectId2);
                linking.setCreatedAt(System.currentTimeMillis());

                toBeInserted.add(linking);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingStationLinkingRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
