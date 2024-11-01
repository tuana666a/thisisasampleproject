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
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.utils.JsonUtils;
import java.util.Optional;

import static java.util.Objects.isNull;
import java.util.Set;
import java.util.HashSet;

@Component
@Slf4j
@Profile("consumer")
public class MapTspParkingHistoryConsumer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired ParkingStationService parkingStationService;
    public static Set<String> allowedTspParkingHistoryStatus = new HashSet<String>() {
        {
            add("in");
            add("out");
        }
    };

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.mapTspParkingHistory, autoDelete = "false"))
    // FIXME: bui manh truong
    public void mapToParkingHistory(MapTspParkingHistoryMessage message) {
        TspParkingHistory tspParkingHistory = message.getTspParkingHistory();

        // === prepare parking station ===
        var parkingStationId = tspParkingHistory.getParkingStationId();
        var parkingStation = message.getParkingStation();

        // === prepare tsp parking history ===
        var history = JsonUtils.convert(tspParkingHistory.getRaw(), ParsedTspParkingHistory.class);
        message.setParsedTspParkingHistory(history);

        ParkingSession parkingSession;
        String parkingSessionId = tspParkingHistory.getParkingSessionId();
        if (isNull(parkingSessionId)) {
            parkingSession = new ParkingSession();
            parkingSession.setCreatedAt(System.currentTimeMillis());
            parkingSessionId = parkingSession.getId();
            // newly created parking session's data will be mapped in mapTspParkingHistoryIn
            // consumer or out consumer
        } else {
            parkingSession = mongoTemplate.findById(parkingSessionId, ParkingSession.class);
            if (isNull(parkingSession)) {
                log.error("mapToParkingHistory parkingStation {} parkingSession {} not found",
                        parkingStationId,
                        parkingSessionId);
                return;
            }
        }
        message.setParkingSession(parkingSession);

        // === prepare tsp user vehicle ===
        if (!isNull(history.getUv_id())) {
            var tspUserVehicle = mongoTemplate.findById(history.getUv_id(), TspUserVehicle.class,
                    parkingStationService.getThenCorrectTspUserVehicleCollectionName(parkingStation));
            if (!isNull(tspUserVehicle)) {
                ParsedTspUserVehicle uv = JsonUtils.convert(tspUserVehicle.getRaw(), ParsedTspUserVehicle.class);
                message.setParsedTspUserVehicle(uv);
            }
        }

        // === prepare history status for sending to specific message queue ===
        // NullPointerException possible
        String historyStatus = Optional.ofNullable(history.getStatus()).orElse("null").toLowerCase();
        if (!allowedTspParkingHistoryStatus.contains(historyStatus)) {
            log.warn("mapToParkingHistory history.status {} is not allowed, should be in {}",
                    historyStatus,
                    allowedTspParkingHistoryStatus);
        }

        // === SEND to specific mapping base on history type: in, out
        // The queue name should look like this: map-tsp-parking-history#in,
        // map-tsp-parking-history#out
        rabbitTemplate.convertAndSend("mapTspParkingHistory" + "#" + historyStatus, message);
        log.info("mapToParkingHistory parkingStation {} tspHistory {} tspHistoryStatus {} session {}",
                parkingStationId,
                tspParkingHistory.getId(),
                historyStatus,
                parkingSessionId);
    }
}
