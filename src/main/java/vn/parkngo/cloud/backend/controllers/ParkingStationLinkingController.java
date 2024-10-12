package vn.parkngo.cloud.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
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
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.ParkingStationService;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationLinkingController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private ParkingStationService parkingStationService;

    @Autowired
    private SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;
    private @Autowired AuthService authService;


    @GetMapping("/parking-stations/{parkingStationId}/linkings")
    public ResponseEntity<BaseResponse<List<ParkingStationLinking>>> find(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        List<ParkingStationLinking> linkings = simpleParkingStationLinkingRepository.findById1(parkingStationId);
        linkings.addAll(simpleParkingStationLinkingRepository.findById2(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(linkings));
    }

    @GetMapping("/parking-stations/{parkingStationId}/linkings/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> findLinkedParkingStations(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        List<ParkingStation> parkingStations = parkingStationService.findLinkingParkingStations(parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/linkings/{linkingId}")
    public ResponseEntity<BaseResponse<ParkingStationLinking>> deleteOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("linkingId") String linkingId
    ) throws SafeException {
        ParkingStationLinking linking = simpleParkingStationLinkingRepository.findByIdAndId1(linkingId, parkingStationId)
                .orElseGet(() -> simpleParkingStationLinkingRepository.findByIdAndId2(linkingId, parkingStationId).orElse(null));
        if (linking == null) throw new NotFoundException(NS.builder().parkingStations().links(linkingId));

        simpleParkingStationLinkingRepository.deleteById(linkingId);
        return ResponseEntity.ok(BaseResponse.success(linking));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/linkings/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        List<ParkingStationLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(linkingId -> {
            try {
                ParkingStationLinking linking = simpleParkingStationLinkingRepository.findByIdAndId1(linkingId, parkingStationId)
                        .orElse(simpleParkingStationLinkingRepository.findByIdAndId2(linkingId, parkingStationId)
                                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations().links(linkingId))));
                linkingsToDelete.add(linking);
                return (BaseResponse.success());
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingStationLinkingRepository.deleteAll(linkingsToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/linkings/parking-stations/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByOtherParkingStationIds(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        List<ParkingStationLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(otherParkingStationId -> {
            try {
                ParkingStationLinking linking1 = simpleParkingStationLinkingRepository.findById1AndId2(otherParkingStationId, parkingStationId).orElse(null);
                ParkingStationLinking linking2 = simpleParkingStationLinkingRepository.findById1AndId2(otherParkingStationId, parkingStationId).orElse(null);
                if (linking1 == null && linking2 == null) {
                    throw new NotFoundException(NS.builder().parkingStations(parkingStationId).links().parkingStations(otherParkingStationId));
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

    @PostMapping("/parking-stations/linkings")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateParkingStationLinkingRequest> bodies
    ) throws SafeException {
        List<ParkingStationLinking> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String id1 = body.getId1();
                String id2 = body.getId2();

                simpleParkingStationRepository.findById(id1).orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(id1)));
                simpleParkingStationRepository.findById(id2).orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(id2)));

                if (parkingStationService.isLinking(id1, id2)) {
                    throw new ExistedException(NS.builder().parkingStations(id1).links().parkingStations(id2));
                }

                ParkingStationLinking linking = new ParkingStationLinking();
                linking.setId1(id1);
                linking.setId2(id2);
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
