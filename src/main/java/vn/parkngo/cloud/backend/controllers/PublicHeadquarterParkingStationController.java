package vn.parkngo.cloud.backend.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ParkingStationCurrentStatus;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.ParkingStationService;

import java.util.List;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class PublicHeadquarterParkingStationController {

    @Autowired
    private HeadquarterService headquarterService;

    private @Autowired ParkingStationService parkingStationService;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/public/headquarters/{headquarterId}/parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> find(
            @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }

        List<ParkingStation> parkingStations = mongoTemplate.find(new Query(Criteria.where(KParkingStation.headquarterId).is(headquarterId)), ParkingStation.class);

        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @GetMapping("/public/headquarters/{headquarterId}/parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<ParkingStation>> findById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(parkingStation));
    }

    @GetMapping("/public/headquarters/{headquarterId}/parking-stations/{parkingStationId}/current-status")
    public ResponseEntity<BaseResponse<ParkingStationCurrentStatus>> getCurrentStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        ParkingStationCurrentStatus currentStatusResponse = parkingStationService.getCurrentStatusByIdAndHeadquarterId(parkingStationId, headquarterId);
        return ResponseEntity.ok(BaseResponse.success(currentStatusResponse));
    }
}
