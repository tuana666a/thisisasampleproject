package vn.parkngo.cloud.backend.consumers;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import lombok.extern.slf4j.Slf4j;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardUsingStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParsedTspUser;
import vn.parkngo.cloud.backend.models.ParsedTspUserVehicle;
import vn.parkngo.cloud.backend.models.ParsedTspVehicle;
import vn.parkngo.cloud.backend.payloads.MapTspUserVehicleMessage;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.utils.JsonUtils;
import vn.parkngo.cloud.backend.utils.TspUtils;

import java.util.Objects;
import static java.util.Objects.isNull;

@Slf4j
public class MapTspUserVehicleToParkingCardConsumer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired TspUtils tspUtils;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired ParkingStationService parkingStationService;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.mapTspUserVehicleToParkingCard, autoDelete = "false"))
    public void mapTspUserVehicleToParkingCard(MapTspUserVehicleMessage message) {
        var tspUserVehicle = message.getTspUserVehicle();
        var parkingStationId = message.getParkingStationId();
        var parkingStation = message.getParkingStation();

        // TODO: scan for duplicate tsp user vehicle and parking card mapping
        String parkingCardId = tspUserVehicle.getParkingCardId();
        ParkingCard parkingCard;
        if (isNull(parkingCardId)) {
            // need to manually create parking card instead of upsert is because of custom
            // id generation
            parkingCard = new ParkingCard();
            parkingCardId = parkingCard.getId();
        } else {
            parkingCard = mongoTemplate.findById(parkingCardId, ParkingCard.class);
            if (isNull(parkingCard)) {
                log.warn("mapTspUserVehicleToParkingCard parkingStation {} parkingCard {} not found",
                        parkingStationId,
                        parkingCardId);
                return;
            }
        }

        ParsedTspUserVehicle uv = JsonUtils.convert(tspUserVehicle.getRaw(), ParsedTspUserVehicle.class);
        // FIXME: bui manh truong
        if (uv.getUser() == null)
            uv.setUser(new ParsedTspUser());
        if (uv.getVehicle() == null)
            uv.setVehicle(new ParsedTspVehicle());

        parkingCard.setCode(uv.getUser().getNearcard());

        parkingCard.setParkingStationId(parkingStationId);
        parkingCard.setHeadquarterId(parkingStation.getHeadquarterId());

        parkingCard.setCustomerPhoneNumber(uv.getUser().getPhone());
        parkingCard.setCustomerFullName(uv.getUser().getFullname());
        parkingCard.setCustomerEmail(uv.getUser().getEmail());

        parkingCard.setParkingVehiclePlateNumber(uv.getVehicle().getPlate());
        parkingCard.setParkingVehicleType(tspUtils.getMapVehicleType().get(uv.getVehicle().getType()));
        parkingCard.setParkingVehicleColor(uv.getVehicle().getColor());
        parkingCard.setParkingVehicleBrand(uv.getVehicle().getBrand());

        if (uv.getTicket() != null) {
            parkingCard.setStartedAt(uv.getTicket().getStart_date() * 1000);
            parkingCard.setExpiredAt(uv.getTicket().getEnd_date() * 1000);
            var activateStatus = uv.getTicket().getIs_disable() ? ParkingCardActivateStatus.DE_ACTIVATED
                    : ParkingCardActivateStatus.ACTIVATED;
            parkingCard.setActivateStatus(activateStatus);
        }

        if (Objects.equals(uv.getIo_status(), "ENTRANCE")) {
            parkingCard.setUsingStatus(ParkingCardUsingStatus.IN_PARKING_STATION);
        } else if (Objects.equals(uv.getIo_status(), "EXIT")) {
            parkingCard.setUsingStatus(ParkingCardUsingStatus.OUT_PARKING_STATION);
        }

        parkingCard.setQrCode(uv.getUser().getQr_code());

        tspUserVehicle.setParkingCardId(parkingCardId);
        tspUserVehicle.setParkingStationId(parkingStationId);

        mongoTemplate.save(parkingCard);
        mongoTemplate.save(tspUserVehicle, parkingStationService.getThenCorrectTspUserVehicleCollectionName(parkingStation));

        rabbitTemplate.convertAndSend(QueueName.createEndUserHasParkingCardFromParkingCardPhoneNumber, parkingCard);
        log.info("mapTspUserVehicleToParkingCard parkingStation {} tspUv {} card {}", parkingStationId,
                tspUserVehicle.getId(), parkingCardId);
    }
}
