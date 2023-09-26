package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspUpstreamOpLogUserVehicle;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyMessage2;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
@Slf4j
public class ParkingStationTspUpstreamUserVehicleController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;

    @PostMapping("/{parkingStationId}/tsp-upstream/user-vehicles/op-logs")
    public ResponseEntity<BaseResponse<?>> createManyV2(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<Op<Object>> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        TspUpstreamOpLogUserVehicle opLog = new TspUpstreamOpLogUserVehicle();
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setParkingStationId(parkingStationObjectId);
        opLog.setOps(bodies.getData());
        mongoTemplate.save(opLog);
        ManyMessage2<Object> message = new ManyMessage2<>();
        message.setParkingStationId(parkingStationObjectId);
        message.setData(bodies.getData().stream().map(x -> x.getObject()).collect(Collectors.toList()));
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD_V2, message);
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_USER_VEHICLE_TO_END_USER_ACCOUNT_V2, message);
        return ResponseEntity.ok(BaseResponse.success());
    }
}
