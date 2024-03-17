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
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.QTspDownstreamOpLogUserVehicleCheckpoint;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicle;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicleCheckpoint;
import vn.parkngo.cloud.backend.models.UpdateTspDownstreamOpLogUserVehicle;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleTspDownstreamOpLogUserVehicleCheckpointRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspDownstreamOpLogUserVehicleRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.utils.C;

import java.util.List;

@Getter
@Setter
@RestController
@RequestMapping("/api/parking-stations")
public class ParkingStationTspDownstreamOpLogUserVehicleController {
    @Autowired
    private SimpleTspDownstreamOpLogUserVehicleRepository simpleTspDownstreamOpLogUserVehicleRepository;

    @Autowired
    private SimpleTspDownstreamOpLogUserVehicleCheckpointRepository simpleTspDownstreamOpLogUserVehicleCheckpointRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/{opLogId}/nexts")
    public ResponseEntity<BaseResponse<List<TspDownstreamOpLogUserVehicle>>> nexts(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("opLogId") String opLogId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().parkingStations(parkingStationId));
        Criteria c = C.id.gt(opLogId)
                .and(UpdateTspDownstreamOpLogUserVehicle.parkingStationId).is(parkingStationId)
                .and(UpdateTspDownstreamOpLogUserVehicle.ack).is(false);
        List<TspDownstreamOpLogUserVehicle> opLogs = mongoTemplate.find(new Query(c).limit(50), TspDownstreamOpLogUserVehicle.class);

        return ResponseEntity.ok(BaseResponse.success(opLogs));
    }

    @PutMapping("/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/{opLogId}/ack")
    public ResponseEntity<BaseResponse<String>> ack(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("opLogId") String opLogId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        authService.hasRoleLvGteActionLv("Put", NS.builder().parkingStations(parkingStationId));
        mongoTemplate.updateFirst(
                new Query(C.id(opLogId).and(UpdateTspDownstreamOpLogUserVehicle.parkingStationId).is(parkingStationId)),
                UpdateTspDownstreamOpLogUserVehicle.builder().ack(true).build(),
                TspDownstreamOpLogUserVehicle.class
        );
        // TODO: optimize as updating checkpoint will be async
        TspDownstreamOpLogUserVehicleCheckpoint checkpoint = simpleTspDownstreamOpLogUserVehicleCheckpointRepository
                .findOne(QTspDownstreamOpLogUserVehicleCheckpoint.tspDownstreamOpLogUserVehicleCheckpoint.parkingStationId.eq(parkingStationId)
                        .and(QTspDownstreamOpLogUserVehicleCheckpoint.tspDownstreamOpLogUserVehicleCheckpoint.softwareAccountId.eq(accountId)))
                .orElseGet(() -> {
                    TspDownstreamOpLogUserVehicleCheckpoint c = new TspDownstreamOpLogUserVehicleCheckpoint();
                    c.setParkingStationId(parkingStationId);
                    c.setSoftwareAccountId(accountId);
                    return c;
                });
        if (opLogId.compareTo(checkpoint.getOpLogId()) > 0) {
            checkpoint.setOpLogId(opLogId);
            simpleTspDownstreamOpLogUserVehicleCheckpointRepository.save(checkpoint);
        }
        return ResponseEntity.ok(BaseResponse.success(opLogId));
    }

    @GetMapping("/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/checkpoint")
    public ResponseEntity<BaseResponse<TspDownstreamOpLogUserVehicleCheckpoint>> getCheckpoint(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        authService.hasRoleLvGteActionLv("Get", NS.builder().parkingStations(parkingStationId));
        QTspDownstreamOpLogUserVehicleCheckpoint q = QTspDownstreamOpLogUserVehicleCheckpoint.tspDownstreamOpLogUserVehicleCheckpoint;
        TspDownstreamOpLogUserVehicleCheckpoint checkpoint = simpleTspDownstreamOpLogUserVehicleCheckpointRepository
                .findOne(q.softwareAccountId.eq(accountId).and(q.parkingStationId.eq(parkingStationId)))
                .orElse(new TspDownstreamOpLogUserVehicleCheckpoint());
        return ResponseEntity.ok(BaseResponse.success(checkpoint));
    }
}
