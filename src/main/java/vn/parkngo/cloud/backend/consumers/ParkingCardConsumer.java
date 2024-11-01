package vn.parkngo.cloud.backend.consumers;

import static java.util.Objects.isNull;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParkingStation;

@Component
@Slf4j
@Profile("consumer")
public class ParkingCardConsumer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;

    @RabbitListener(queuesToDeclare = { @Queue(name = QueueName.whenParkingCardUpdated, autoDelete = "false") })
    public void whenParkingCardUpdated(ParkingCard parkingCard) {
        String parkingStationId = parkingCard.getParkingStationId();
        try {
            var parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
            if (isNull(parkingStation))
                throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
            rabbitTemplate.convertAndSend(QueueName.createEndUserHasParkingCardFromParkingCardPhoneNumber, parkingCard);
            if (parkingStation.getIsTspBackSyncEnabled()) {
                rabbitTemplate.convertAndSend(QueueName.createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated, parkingCard);
            }
        } catch (SafeException e) {
            log.warn("whenParkingCardUpdated parkingStation {} parkingCard {} error: {}",
                    parkingStationId,
                    parkingCard.getId(),
                    e.toResponse());
        }
    }

    @RabbitListener(queuesToDeclare = { @Queue(name = QueueName.whenParkingCardCreated, autoDelete = "false") })
    public void whenParkingCardCreated(ParkingCard parkingCard) {
        String parkingStationId = parkingCard.getParkingStationId();
        try {
            var parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
            if (isNull(parkingStation))
                throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
            rabbitTemplate.convertAndSend(QueueName.createEndUserHasParkingCardFromParkingCardPhoneNumber, parkingCard);
            if (parkingStation.getIsTspBackSyncEnabled()) {
                rabbitTemplate.convertAndSend(QueueName.createTspDownstreamOpLogUserVehicleWhenParkingCardCreated, parkingCard);
            }
        } catch (SafeException e) {
            log.warn("whenParkingCardCreated parkingStation {} parkingCard {} error: {}",
                    parkingStationId,
                    parkingCard.getId(),
                    e.toResponse());
        }
    }
}
