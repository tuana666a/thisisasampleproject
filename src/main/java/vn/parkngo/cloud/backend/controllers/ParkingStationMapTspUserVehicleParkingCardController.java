package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KMapTspUserVehicleParkingCard;
import vn.parkngo.cloud.backend.models.MapTspUserVehicleParkingCard;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UpdateMapTspUserVehicleParkingCard;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateMapTspUserVehicleParkingCardRequest;

import java.util.Optional;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
@Slf4j
public class ParkingStationMapTspUserVehicleParkingCardController {
    private @Autowired MongoTemplate mongoTemplate;

    @PostMapping("/{parkingStationId}/map-tsp-user-vehicle-parking-card")
    public ResponseEntity<BaseResponse<?>> upsert(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody UpdateMapTspUserVehicleParkingCardRequest body
    ) throws SafeException {
        ParkingStation parkingStation = Optional.ofNullable(mongoTemplate.findById(parkingStationId, ParkingStation.class))
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        MapTspUserVehicleParkingCard mapCard = mongoTemplate.findOne(new Query(
                Criteria.where(KMapTspUserVehicleParkingCard.parkingCardId).is(body.getParkingCardId())
                        .and(KMapTspUserVehicleParkingCard.parkingStationId).is(parkingStationId)
                        .and(KMapTspUserVehicleParkingCard.tspUserVehicleId).is(body.getTspUserVehicleId())
        ), MapTspUserVehicleParkingCard.class);
        if (isNull(mapCard)) {
            mapCard = new MapTspUserVehicleParkingCard();
            mapCard.setParkingCardId(body.getParkingCardId());
            mapCard.setParkingStationId(parkingStationId);
            mapCard.setTspUserVehicleId(body.getTspUserVehicleId());
            mongoTemplate.save(mapCard);
        }
        return ResponseEntity.ok(BaseResponse.success());
    }
}
