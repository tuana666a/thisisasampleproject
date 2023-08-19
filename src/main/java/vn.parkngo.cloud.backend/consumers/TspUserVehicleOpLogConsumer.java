package vn.parkngo.cloud.backend.consumers;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.OperationType;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.EndUserAccountMessage;
import vn.parkngo.cloud.backend.payloads.EndUserRegisterParkingStationMessage;
import vn.parkngo.cloud.backend.payloads.ParkingStationMessage;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleOpLogRepository;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;

@Component
@Slf4j
public class TspUserVehicleOpLogConsumer {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleTspUserVehicleOpLogRepository simpleTspUserVehicleOpLogRepository;

    @Autowired
    private AutoMapper autoMapper;

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_UPDATED_OP_LOG, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.UPDATED),
    })
    public void onUpdate(TspUserVehicle tspUserVehicle) {
        TspUserVehicleOp op = new TspUserVehicleOp();
        op.setType(OperationType.UPDATE);
        op.setObject(tspUserVehicle);
        op.setTimestamp(System.currentTimeMillis());

        List<TspUserVehicleOp> ops = new LinkedList<>();
        ops.add(op);

        TspUserVehicleOpLog opLog = new TspUserVehicleOpLog();
        opLog.setOps(ops);
        opLog.setParking_station_id(tspUserVehicle.getParking_station_id());
        opLog.setCreated_at(System.currentTimeMillis());

        TspUserVehicleOpLog savedOpLog = simpleTspUserVehicleOpLogRepository.save(opLog);

        log.info("onUpdate {} op-logs {}", tspUserVehicle.getId(), savedOpLog.getId());
    }

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.CREATED),
    })
    public void onCreate(TspUserVehicle tspUserVehicle) {
        TspUserVehicleOp op = new TspUserVehicleOp();
        op.setType(OperationType.INSERT);
        op.setObject(tspUserVehicle);
        op.setTimestamp(System.currentTimeMillis());

        List<TspUserVehicleOp> ops = new LinkedList<>();
        ops.add(op);

        TspUserVehicleOpLog opLog = new TspUserVehicleOpLog();
        opLog.setOps(ops);
        opLog.setParking_station_id(tspUserVehicle.getParking_station_id());
        opLog.setCreated_at(System.currentTimeMillis());

        TspUserVehicleOpLog savedOpLog = simpleTspUserVehicleOpLogRepository.save(opLog);

        log.info("onCreate {} op-logs {}", tspUserVehicle.getId(), savedOpLog.getId());
    }

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION), exchange = @Exchange(name = NS.END_USERS_REGISTER_PARKING_STATIONS), key = RoutingKey.CREATED)
    })
    public void onEndUserRegisterParkingStation(EndUserRegisterParkingStationMessage message) {
        try {
            ParkingStationMessage parkingStationMessage = message.getParkingStationMessage();
            EndUserAccountMessage endUserAccountMessage = message.getEndUserAccountMessage();

            if (endUserAccountMessage == null) {
                log.warn("onEndUserRegisterParkingStation endUserAccountMessage is null");
                return;
            }

            if (parkingStationMessage == null) {
                log.warn("onEndUserRegisterParkingStation parkingStationMessage is null");
                return;
            }

            EndUserAccount endUserAccount = autoMapper.convert(endUserAccountMessage, EndUserAccount.class);
            ParkingStation parkingStation = autoMapper.convert(parkingStationMessage, ParkingStation.class);

            vn.parkngo.cloud.backend.models.TspUser tspUser = new TspUser();
            tspUser.setPhone(endUserAccount.getPhoneNumber());
            tspUser.setEmail(endUserAccount.getEmail());
            tspUser.setFullname(endUserAccount.getFullName());

            TspUserVehicle tspUserVehicle = new TspUserVehicle();
            tspUserVehicle.setUser(tspUser);

            TspUserVehicleOp op = new TspUserVehicleOp();
            op.setType(OperationType.INSERT);
            op.setObject(tspUserVehicle);
            op.setTimestamp(System.currentTimeMillis());

            List<TspUserVehicleOp> ops = new LinkedList<>();
            ops.add(op);

            TspUserVehicleOpLog opLog = new TspUserVehicleOpLog();
            opLog.setOps(ops);
            opLog.setParking_station_id(parkingStation.getId());
            opLog.setCreated_at(System.currentTimeMillis());
            opLog.setCreated_by("QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION");

            TspUserVehicleOpLog savedOpLog = simpleTspUserVehicleOpLogRepository.save(opLog);

            log.info("tsp-user-vehicles {} op-logs {} (create) when end user register parking station", tspUserVehicle.getId(), savedOpLog.getId());
        } catch (AutoMapperException e) {
            log.error("", e);
        }
    }
}
