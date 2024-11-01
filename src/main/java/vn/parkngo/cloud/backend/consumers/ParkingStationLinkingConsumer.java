package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.KParkingStationLinking;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationLinkingRepository;

import java.util.List;

@Component
@Slf4j
@Profile("consumer")
public class ParkingStationLinkingConsumer {
    @Autowired
    private SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.deleteParkingStationLinkingWhenParkingStationDeleted, autoDelete = "false"))
    public void deleteWhenParkingStationDeleted(ParkingStation parkingStation) {
        var parkingStationId = parkingStation.getId();
        List<ParkingStationLinking> linkings = mongoTemplate.find(new Query(new Criteria().orOperator(
                Criteria.where(KParkingStationLinking.id1).is(parkingStationId),
                Criteria.where(KParkingStationLinking.id2).is(parkingStationId))), ParkingStationLinking.class);
        simpleParkingStationLinkingRepository.deleteAll(linkings);
        log.info("deleteWhenParkingStationDeleted parkingStation {} linkings {}", parkingStationId, linkings);
    }
}
