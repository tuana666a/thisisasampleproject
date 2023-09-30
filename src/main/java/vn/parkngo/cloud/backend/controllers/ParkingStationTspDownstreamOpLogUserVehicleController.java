package vn.parkngo.cloud.backend.controllers;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.QTspDownstreamOpLogUserVehicleCheckpoint;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicleCheckpoint;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicle;
import vn.parkngo.cloud.backend.models.UpdateTspDownstreamOpLogUserVehicle;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleTspDownstreamOpLogUserVehicleCheckpointRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspDownstreamOpLogUserVehicleRepository;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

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

    @GetMapping("/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/{opId}/nexts")
    public ResponseEntity<BaseResponse<List<TspDownstreamOpLogUserVehicle>>> nexts(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("opId") String opId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId opObjectId = ObjectIdUtils.force(opId);

        Criteria c = C.id.gt(opObjectId)
                .and(UpdateTspDownstreamOpLogUserVehicle.parkingStationId).is(parkingStationObjectId)
                .and(UpdateTspDownstreamOpLogUserVehicle.ack).is(false);
        List<TspDownstreamOpLogUserVehicle> opLogs = mongoTemplate.find(new Query(c).limit(50), TspDownstreamOpLogUserVehicle.class);

        return ResponseEntity.ok(BaseResponse.success(opLogs));
    }

    @PutMapping("/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/{opId}/ack")
    public ResponseEntity<BaseResponse<String>> ack(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("opId") String opId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId softwareAccountId = ObjectIdUtils.force(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId opObjectId = ObjectIdUtils.force(opId);
        mongoTemplate.updateFirst(
                new Query(C.id(opObjectId).and(UpdateTspDownstreamOpLogUserVehicle.parkingStationId).is(parkingStationObjectId)),
                UpdateTspDownstreamOpLogUserVehicle.ack(true),
                TspDownstreamOpLogUserVehicle.class
        );
        TspDownstreamOpLogUserVehicleCheckpoint checkpoint = simpleTspDownstreamOpLogUserVehicleCheckpointRepository
                .findOne(QTspDownstreamOpLogUserVehicleCheckpoint.tspDownstreamOpLogUserVehicleCheckpoint.parkingStationId.eq(parkingStationObjectId)
                        .and(QTspDownstreamOpLogUserVehicleCheckpoint.tspDownstreamOpLogUserVehicleCheckpoint.softwareAccountId.eq(softwareAccountId)))
                .orElseGet(() -> {
                    TspDownstreamOpLogUserVehicleCheckpoint c = new TspDownstreamOpLogUserVehicleCheckpoint();
                    c.setParkingStationId(parkingStationObjectId);
                    c.setSoftwareAccountId(softwareAccountId);
                    return c;
                });
        if (ObjectIdUtils.gt(opObjectId, checkpoint.getOpId())) {
            checkpoint.setOpId(opObjectId);
            simpleTspDownstreamOpLogUserVehicleCheckpointRepository.save(checkpoint);
        }
        return ResponseEntity.ok(BaseResponse.success(opObjectId.toString()));
    }

    @GetMapping("/{parkingStationId}/tsp-downstream/user-vehicles/op-logs/checkpoint")
    public ResponseEntity<BaseResponse<TspDownstreamOpLogUserVehicleCheckpoint>> getCheckpoint(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        QTspDownstreamOpLogUserVehicleCheckpoint q = QTspDownstreamOpLogUserVehicleCheckpoint.tspDownstreamOpLogUserVehicleCheckpoint;
        TspDownstreamOpLogUserVehicleCheckpoint checkpoint = simpleTspDownstreamOpLogUserVehicleCheckpointRepository
                .findOne(q.softwareAccountId.eq(accountObjectId).and(q.parkingStationId.eq(parkingStationObjectId)))
                .orElse(new TspDownstreamOpLogUserVehicleCheckpoint());

        return ResponseEntity.ok(BaseResponse.success(checkpoint));
    }
}
