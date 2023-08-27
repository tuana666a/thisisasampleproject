package vn.parkngo.cloud.backend.controllers;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.QTspUserVehicleOpCheckpoint;
import vn.parkngo.cloud.backend.models.TspUserVehicleOpCheckpoint;
import vn.parkngo.cloud.backend.models.TspUserVehicleOpLog;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleOpCheckpointRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleOpLogRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.util.List;

@Getter
@Setter
@RestController
@RequestMapping("/api/parking-stations")
public class ParkingStationTspUserVehicleOpLogController {
    @Autowired
    private SimpleTspUserVehicleOpLogRepository simpleTspUserVehicleOpLogRepository;

    @Autowired
    private SimpleTspUserVehicleOpCheckpointRepository simpleTspUserVehicleOpCheckpointRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @GetMapping("/{parkingStationId}/tsp/user-vehicles/op-logs/{opId}/nexts")
    public ResponseEntity<BaseResponse<List<TspUserVehicleOpLog>>> nexts(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("opId") String opId
    ) throws AutoMapperException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId opObjectId = ObjectIdUtils.requireObjectId(opId);

        Query query = new Query(Criteria.where("_id").gt(opObjectId).and("parking_station_id").is(parkingStationObjectId)).limit(50);
        List<TspUserVehicleOpLog> opLogs = mongoTemplate.find(query, TspUserVehicleOpLog.class);

        return ResponseEntity.ok(BaseResponse.success(opLogs));
    }

    @PutMapping("/{parkingStationId}/tsp/user-vehicles/op-logs/{opId}/ack")
    public ResponseEntity<BaseResponse<String>> ack(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("opId") String opId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId softwareAccountId = ObjectIdUtils.requireObjectId(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId opObjectId = ObjectIdUtils.requireObjectId(opId);

        QTspUserVehicleOpCheckpoint q = QTspUserVehicleOpCheckpoint.tspUserVehicleOpCheckpoint;
        TspUserVehicleOpCheckpoint checkpoint = simpleTspUserVehicleOpCheckpointRepository
                .findOne(q.parking_station_id.eq(parkingStationObjectId)
                        .and(q.software_account_id.eq(softwareAccountId)))
                .orElse(new TspUserVehicleOpCheckpoint());

        checkpoint.setParking_station_id(parkingStationObjectId);
        checkpoint.setSoftware_account_id(softwareAccountId);
        checkpoint.setOp_id(opObjectId);

        simpleTspUserVehicleOpCheckpointRepository.save(checkpoint);

        mongoTemplate.findAndModify(new Query(Criteria.where("_id").is(opObjectId).and("parking_station_id").is(parkingStationObjectId)),
                Update.update("ack", true), TspUserVehicleOpLog.class);

        return ResponseEntity.ok(BaseResponse.success(opObjectId.toString()));
    }

    @GetMapping("/{parkingStationId}/tsp/user-vehicles/op-checkpoint")
    public ResponseEntity<BaseResponse<TspUserVehicleOpCheckpoint>> currentCheckpoint(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        QTspUserVehicleOpCheckpoint q = QTspUserVehicleOpCheckpoint.tspUserVehicleOpCheckpoint;
        TspUserVehicleOpCheckpoint checkpoint = simpleTspUserVehicleOpCheckpointRepository
                .findOne(q.software_account_id.eq(accountObjectId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElse(new TspUserVehicleOpCheckpoint());

        return ResponseEntity.ok(BaseResponse.success(checkpoint));
    }
}
