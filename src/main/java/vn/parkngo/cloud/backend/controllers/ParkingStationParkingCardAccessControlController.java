package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.ParkingCardAccessControlExistedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.Headquarter;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParkingCardAccessControl;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingStationAccessControlRequest;
import vn.parkngo.cloud.backend.payloads.HeadquarterIdRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardAccessControlRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingCardAccessControlController {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingCardAccessControlRepository simpleParkingCardAccessControlRepository;

    @Autowired
    private SimpleHeadquarterRepository simpleHeadquarterRepository;

    @PostMapping("/{parkingStationId}/parking-cards/{parkingCardId}/parking-station-access-controls")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createAccessParkingStations(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ManyRequest<CreateParkingStationAccessControlRequest> bodies
    ) throws SafeException {
        if (!simpleParkingStationRepository.existsById(parkingStationId)) {
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        }

        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));
        List<ParkingCardAccessControl> toBeSaved = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String otherParkingStationId = body.getParkingStationId();
                ParkingStation otherParkingStation = simpleParkingStationRepository.findById(otherParkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(otherParkingStationId)));

                if (simpleParkingCardAccessControlRepository.existsByParkingCardIdAndParkingStationId(parkingCardId, otherParkingStationId)) {
                    throw new ParkingCardAccessControlExistedException(parkingCardId, otherParkingStationId);
                }

                ParkingCardAccessControl accessControl = new ParkingCardAccessControl();
                accessControl.setParkingCardId(parkingCard.getId());
                accessControl.setParkingCardCode(parkingCard.getCode());
                accessControl.setParkingStationId(otherParkingStation.getId());
                accessControl.setCreatedAt(System.currentTimeMillis());

                toBeSaved.add(accessControl);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingCardAccessControlRepository.saveAll(toBeSaved);

        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/{parkingStationId}/parking-cards/{parkingCardId}/headquarter-access-controls")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createAccessHeadquarters(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ManyRequest<HeadquarterIdRequest> bodies
    ) throws SafeException {
        if (!simpleParkingStationRepository.existsById(parkingStationId)) {
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        }
        List<ParkingCardAccessControl> toBeSaved = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String otherHeadquarterId = body.getHeadquarterId();

                if (simpleParkingCardAccessControlRepository.existsByParkingCardIdAndHeadquarterId(parkingCardId, otherHeadquarterId)) {
                    throw new ParkingCardAccessControlExistedException(parkingCardId, null, otherHeadquarterId);
                }

                Headquarter otherHeadquarter = simpleHeadquarterRepository.findById(otherHeadquarterId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(otherHeadquarterId)));
                ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndParkingStationId(parkingCardId, parkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingCards(parkingCardId)));

                ParkingCardAccessControl accessControl = new ParkingCardAccessControl();
                accessControl.setParkingCardId(parkingCard.getId());
                accessControl.setParkingCardCode(parkingCard.getCode());
                accessControl.setHeadquarterId(otherHeadquarter.getId());
                accessControl.setCreatedAt(System.currentTimeMillis());
                toBeSaved.add(accessControl);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleParkingCardAccessControlRepository.saveAll(toBeSaved);

        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
