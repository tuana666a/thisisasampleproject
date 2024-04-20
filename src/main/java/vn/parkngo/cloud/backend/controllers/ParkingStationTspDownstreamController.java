package vn.parkngo.cloud.backend.controllers;

import lombok.Getter;
import lombok.Setter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleTspDownstreamOpLogUserVehicleCheckpointRepository;
import vn.parkngo.cloud.backend.services.AuthService;

import java.util.List;

import static java.util.Objects.isNull;

@Getter
@Setter
@RestController
@RequestMapping("/api")
public class ParkingStationTspDownstreamController {

    @Autowired
    private SimpleTspDownstreamOpLogUserVehicleCheckpointRepository simpleTspDownstreamOpLogUserVehicleCheckpointRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/parking-stations/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/{opLogId}/nexts")
    public ResponseEntity<BaseResponse<List<TspDownstreamOpLogUserVehicle>>> nexts(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("opLogId") String opLogId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        List<TspDownstreamOpLogUserVehicle> opLogs = mongoTemplate.find(new Query(
                Criteria.where(KTspDownstreamOpLogUserVehicle.id).gt(opLogId)
                        .and(KTspDownstreamOpLogUserVehicle.parkingStationId).is(parkingStationId)
                        .and(KTspDownstreamOpLogUserVehicle.ack).is(false)
        ).limit(50), TspDownstreamOpLogUserVehicle.class, parkingStation.getTspDownStreamOpLogUserVehicleCollectionName());

        return ResponseEntity.ok(BaseResponse.success(opLogs));
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/{opLogId}/ack")
    public ResponseEntity<BaseResponse<String>> ack(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("opLogId") String opLogId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        mongoTemplate.updateFirst(
                new Query(Criteria.where(KTspDownstreamOpLogUserVehicle.id).is(opLogId).and(KTspDownstreamOpLogUserVehicle.parkingStationId).is(parkingStationId)),
                UpdateTspDownstreamOpLogUserVehicle.builder().ack(true).build(),
                TspDownstreamOpLogUserVehicle.class,
                parkingStation.getTspDownStreamOpLogUserVehicleCollectionName()
        );
        // TODO: optimize as updating checkpoint will be async
        TspDownstreamOpLogUserVehicleCheckpoint checkpoint = mongoTemplate.findOne(new Query(
                Criteria.where(KTspDownstreamOpLogUserVehicleCheckpoint.parkingStationId).is(parkingStationId)
                        .and(KTspDownstreamOpLogUserVehicleCheckpoint.softwareAccountId).is(accountId)
        ), TspDownstreamOpLogUserVehicleCheckpoint.class);
        if (isNull(checkpoint)) {
            checkpoint = new TspDownstreamOpLogUserVehicleCheckpoint();
            checkpoint.setParkingStationId(parkingStationId);
            checkpoint.setSoftwareAccountId(accountId);
        }
        if (opLogId.compareTo(checkpoint.getOpLogId()) > 0) {
            checkpoint.setOpLogId(opLogId);
            simpleTspDownstreamOpLogUserVehicleCheckpointRepository.save(checkpoint);
        }
        return ResponseEntity.ok(BaseResponse.success(opLogId));
    }

    @GetMapping("/parking-stations/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/checkpoint")
    public ResponseEntity<BaseResponse<TspDownstreamOpLogUserVehicleCheckpoint>> getCheckpoint(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        TspDownstreamOpLogUserVehicleCheckpoint checkpoint = mongoTemplate.findOne(new Query(
                Criteria.where(KTspDownstreamOpLogUserVehicleCheckpoint.parkingStationId).is(parkingStationId)
                        .and(KTspDownstreamOpLogUserVehicleCheckpoint.softwareAccountId).is(accountId)
        ), TspDownstreamOpLogUserVehicleCheckpoint.class);
        if (isNull(checkpoint)) {
            checkpoint = new TspDownstreamOpLogUserVehicleCheckpoint();
        }
        return ResponseEntity.ok(BaseResponse.success(checkpoint));
    }
}
