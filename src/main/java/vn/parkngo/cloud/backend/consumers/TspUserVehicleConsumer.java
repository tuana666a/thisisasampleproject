package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicle;
import vn.parkngo.cloud.backend.payloads.EndUserRegisterParkingStationMessage;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.backend.payloads.TspUser;
import vn.parkngo.cloud.backend.payloads.TspUserVehicle;
import vn.parkngo.cloud.backend.repositories.*;

import java.util.LinkedList;
import java.util.List;

@Component
@Slf4j
@Profile("consumer")
public class TspUserVehicleConsumer {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private SimpleMapTspUserVehicle_EndUserAccountRepository simpleMapTspUserVehicleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleTspDownstreamOpLogUserVehicleRepository simpleTspDownstreamOpLogUserVehicleRepository;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION))
    public void createCreatedOpLogWhenEndUserRegisterParkingStation(EndUserRegisterParkingStationMessage message) {
        EndUserAccount endUserAccount = mongoTemplate.findById(message.getEndUserAccountId(), EndUserAccount.class);
        ParkingStation parkingStation = mongoTemplate.findById(message.getParkingStationId(), ParkingStation.class);
        if (endUserAccount == null) {
            log.warn("onEndUserRegisterParkingStation endUserAccount is null");
            return;
        }

        if (parkingStation == null) {
            log.warn("onEndUserRegisterParkingStation parkingStation is null");
            return;
        }

        TspUser tspUser = new TspUser();
        tspUser.setPhone(endUserAccount.getPhoneNumber());
        tspUser.setEmail(endUserAccount.getEmail());
        tspUser.setFullname(endUserAccount.getFullName());

        TspUserVehicle uv = new TspUserVehicle();
        uv.setUser(tspUser);

        Op<Object> op = new Op<>();
        op.setType(Op.Type.INSERT);
        op.setObject(uv);
        op.setTimestamp(System.currentTimeMillis());

        List<Op<Object>> ops = new LinkedList<>();
        ops.add(op);

        TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
        opLog.setOps(ops);
        opLog.setParkingStationId(parkingStation.getId());
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setCreatedBy("QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION");

        TspDownstreamOpLogUserVehicle savedOpLog = simpleTspDownstreamOpLogUserVehicleRepository.save(opLog);
        log.info("tsp-user-vehicles {} op-logs {} (create) when end user register parking station", uv.getId(), savedOpLog.getId());
    }
}
