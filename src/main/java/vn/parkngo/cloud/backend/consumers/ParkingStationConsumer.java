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
import vn.parkngo.cloud.backend.models.ParkingStation;

@Component
@Slf4j
@Profile("consumer")
public class ParkingStationConsumer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;

    @RabbitListener(queuesToDeclare = { @Queue(name = QueueName.whenParkingStationDeleted, autoDelete = "false") })
    public void whenParkingStationDeleted(ParkingStation parkingStation) {
        rabbitTemplate.convertAndSend(QueueName.deleteParkingStationLinkingWhenParkingStationDeleted, parkingStation);
    }
}
