package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;
import vn.parkngo.cloud.backend.models.QParkingStationLinking;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationLinkingRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.exceptions.InvalidObjectIdException;

import java.util.LinkedList;
import java.util.List;

@Component
@Slf4j
@Profile("consumer")
public class ParkingStationLinkingConsumer {
    @Autowired
    private SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.DELETE_PARKING_STATION_LINKING_BY_PARKING_STATION_ID, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_STATION), key = RoutingKey.NOT_FOUND),
            @QueueBinding(value = @Queue(name = QueueName.DELETE_PARKING_STATION_LINKING_BY_PARKING_STATION_ID, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_STATION), key = RoutingKey.DELETED),
    })
    public void deleteByParkingStationId(String message) {
        try {
            ObjectId parkingStationId = ObjectIdUtils.force(message);
            List<ParkingStationLinking> toBeDeleted = new LinkedList<>();
            simpleParkingStationLinkingRepository
                    .findAll(QParkingStationLinking.parkingStationLinking.id1.eq(parkingStationId)
                            .or(QParkingStationLinking.parkingStationLinking.id2.eq(parkingStationId)))
                    .forEach(toBeDeleted::add);
            log.info("deleteByParkingStationId {} {}", parkingStationId, toBeDeleted);
            simpleParkingStationLinkingRepository.deleteAll(toBeDeleted);
        } catch (InvalidObjectIdException e) {
            log.error("", e);
        }
    }
}
