package vn.parkngo.cloud.backend.consumers;

import java.util.Optional;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import vn.parkngo.cloud.backend.constants.ParkingHistoryType;
import vn.parkngo.cloud.backend.constants.ParkingSessionStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingSession;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParsedTspParkingHistory;
import vn.parkngo.cloud.backend.models.ParsedTspUserVehicle;
import vn.parkngo.cloud.backend.models.TspParkingHistory;
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryMessage;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.utils.TspUtils;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class MapTspParkingHistoryOutConsummer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired TspUtils tspUtils;
    private @Autowired ParkingStationService parkingStationService;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.mapTspParkingHistoryOut, autoDelete = "false"))
    public void mapTspParkingHistoryOut(MapTspParkingHistoryMessage message) {
        TspParkingHistory tspParkingHistory = message.getTspParkingHistory();
        ParsedTspParkingHistory history = message.getParsedTspParkingHistory();
        ParsedTspUserVehicle tspUserVehicle = message.getParsedTspUserVehicle();
        ParkingSession parkingSession = message.getParkingSession();
        ParkingStation parkingStation = message.getParkingStation();
        String parkingStationId = parkingStation.getId();

        ParkingHistory parkingHistory;
        String parkingHistoryId = tspParkingHistory.getParkingHistoryOutId();
        if (isNull(parkingHistoryId)) {
            parkingHistory = new ParkingHistory();
            parkingHistoryId = parkingHistory.getId();
        } else {
            parkingHistory = mongoTemplate.findById(parkingHistoryId, ParkingHistory.class);
            if (isNull(parkingHistory)) {
                log.warn("mapTspParkingHistoryOut parkingStation {} tspHistory {} session {} history {} not found",
                        parkingStationId,
                        tspParkingHistory.getId(),
                        parkingSession.getId(),
                        parkingHistoryId);
                return;
            }
        }
        // init map tsp parking history
        tspParkingHistory.setParkingStationId(parkingStationId);
        tspParkingHistory.setParkingSessionId(parkingSession.getId());
        tspParkingHistory.setParkingHistoryOutId(parkingHistoryId);
        // init parking history
        parkingHistory.setType(ParkingHistoryType.OUT);
        parkingHistory.setRelatedParkingHistoryId(parkingSession.getParkingHistoryInId());
        parkingHistory.setParkingSessionId(parkingSession.getId());
        parkingHistory.setCreatedAt(Optional.ofNullable(history.getAllowed_out_at()).orElse(0L) * 1000);
        // init parking session
        parkingSession.setParkingHistoryOutId(parkingHistory.getId());
        parkingSession.setStatus(ParkingSessionStatus.OUT);
        parkingSession.setInAt(Optional.ofNullable(history.getAllowed_in_at()).orElse(0L) * 1000);
        parkingSession.setOutAt(Optional.ofNullable(history.getAllowed_out_at()).orElse(0L) * 1000);
        // map parking station info
        parkingHistory.setParkingStationId(parkingStationId);
        parkingHistory.setHeadquarterId(parkingStation.getHeadquarterId());
        parkingHistory.setParkingStationName(parkingStation.getName());
        parkingHistory.setParkingStationAddress(parkingStation.getAddress());
        parkingHistory.setParkingStationMapUrl(parkingStation.getMapUrl());
        parkingHistory.setParkingStationLatitude(parkingStation.getLatitude());
        parkingHistory.setParkingStationLongitude(parkingStation.getLongitude());
        // map parking station info
        parkingSession.setParkingStationId(parkingStationId);
        parkingSession.setHeadquarterId(parkingStation.getHeadquarterId());
        parkingSession.setParkingStationName(parkingStation.getName());
        parkingSession.setParkingStationAddress(parkingStation.getAddress());
        parkingSession.setParkingStationMapUrl(parkingStation.getMapUrl());
        parkingSession.setParkingStationLatitude(parkingStation.getLatitude());
        parkingSession.setParkingStationLongitude(parkingStation.getLongitude());
        // map metadata
        parkingHistory.setMoney(history.getMoney());
        parkingHistory.setTspWarningInMessage(history.getWarning_in());
        parkingHistory.setTspWarningOutMessage(history.getWarning_out());
        // map metadata
        parkingSession.setMoney(history.getMoney());
        parkingSession.setTspWarningInMessage(history.getWarning_in());
        parkingSession.setTspWarningOutMessage(history.getWarning_out());
        // map tsp user vehicle
        parkingHistory.setParkingVehiclePlateNumber(history.getPlate());
        parkingSession.setParkingVehiclePlateNumber(history.getPlate());
        if (!isNull(tspUserVehicle)) {
            if (tspUserVehicle.getVehicle() != null) {
                // map uv
                parkingHistory.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
                parkingHistory.setParkingVehicleColor(tspUserVehicle.getVehicle().getColor());
                parkingHistory.setParkingVehicleBrand(tspUserVehicle.getVehicle().getBrand());
                parkingHistory.setTspFarCard(tspUserVehicle.getVehicle().getFar_card());
                // map uv
                parkingSession.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
                parkingSession.setParkingVehicleColor(tspUserVehicle.getVehicle().getColor());
                parkingSession.setParkingVehicleBrand(tspUserVehicle.getVehicle().getBrand());
                parkingSession.setTspFarCard(tspUserVehicle.getVehicle().getFar_card());
            }
            // map user info
            if (tspUserVehicle.getUser() != null) {
                // map user
                parkingHistory.setCustomerPhoneNumber(tspUserVehicle.getUser().getPhone());
                parkingHistory.setCustomerFullName(tspUserVehicle.getUser().getFullname());
                parkingHistory.setCustomerEmail(tspUserVehicle.getUser().getEmail());
                parkingHistory.setTspUserDepartment(tspUserVehicle.getUser().getDepartment());
                parkingHistory.setTspNearCard(tspUserVehicle.getUser().getNearcard());
                // map user
                parkingSession.setCustomerPhoneNumber(tspUserVehicle.getUser().getPhone());
                parkingSession.setCustomerFullName(tspUserVehicle.getUser().getFullname());
                parkingSession.setCustomerEmail(tspUserVehicle.getUser().getEmail());
                parkingSession.setTspUserDepartment(tspUserVehicle.getUser().getDepartment());
                parkingSession.setTspNearCard(tspUserVehicle.getUser().getNearcard());
            }
        }
        mongoTemplate.save(tspParkingHistory, parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation));
        mongoTemplate.save(parkingSession);
        mongoTemplate.save(parkingHistory);
        log.info("mapTspParkingHistoryOut parkingStation {} tspHistory {} session {} history {}",
                parkingStationId,
                tspParkingHistory.getId(),
                parkingSession.getId(),
                parkingHistory.getId());
    }
}
