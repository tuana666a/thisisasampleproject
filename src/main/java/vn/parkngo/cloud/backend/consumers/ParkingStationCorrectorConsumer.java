package vn.parkngo.cloud.backend.consumers;

import static java.util.Objects.isNull;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UpdateParkingStation;
import vn.parkngo.cloud.backend.payloads.CorrectParkingStationRequest;

@Component
@Slf4j
@Profile("consumer")
public class ParkingStationCorrectorConsumer {
    private @Autowired MongoTemplate mongoTemplate;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.correctParkingStationTspDownStreamOpLogUserVehicleCollectionName, autoDelete = "false"))
    public void correctParkingStationTspDownStreamOpLogUserVehicleCollectionName(CorrectParkingStationRequest request) {
        var parkingStationId = request.getParkingStationId();
        if (isNull(parkingStationId)) {
            log.warn("correctParkingStationTspDownStreamOpLogUserVehicleCollectionName request.parkingStationId is null");
            return;
        }
        var collectionName = request.getTspDownStreamOpLogUserVehicleCollectionName();
        var updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().tspDownStreamOpLogUserVehicleCollectionName(collectionName).build(),
                ParkingStation.class);
        log.info("correctParkingStationTspDownStreamOpLogUserVehicleCollectionName parkingStation {} updateResult {}",
                parkingStationId, updateResult.getMatchedCount());
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.correctParkingStationTspSystemLogCollectionName, autoDelete = "false"))
    public void correctParkingStationTspSystemLogCollectionName(CorrectParkingStationRequest request) {
        var parkingStationId = request.getParkingStationId();
        if (isNull(parkingStationId)) {
            log.warn("correctParkingStationTspSystemLogCollectionName request.parkingStationId is null");
            return;
        }
        var collectionName = request.getTspSystemLogCollectionName();
        var updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().tspSystemLogCollectionName(collectionName).build(),
                ParkingStation.class);
        log.info("correctParkingStationTspSystemLogCollectionName parkingStation {} updateResult {}",
                parkingStationId, updateResult.getMatchedCount());
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.correctParkingStationTspParkingHistoryCollectionName, autoDelete = "false"))
    public void correctParkingStationTspParkingHistoryCollectionName(CorrectParkingStationRequest request) {
        var parkingStationId = request.getParkingStationId();
        if (isNull(parkingStationId)) {
            log.warn("correctParkingStationTspParkingHistoryCollectionName request.parkingStationId is null");
            return;
        }
        var collectionName = request.getTspParkingHistoryCollectionName();
        var updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().tspParkingHistoryCollectionName(collectionName).build(),
                ParkingStation.class);
        log.info("correctParkingStationTspParkingHistoryCollectionName parkingStation {} updateResult {}",
                parkingStationId, updateResult.getMatchedCount());
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.correctParkingStationTspAbnormalParkingHistoryCollectionName, autoDelete = "false"))
    public void correctParkingStationTspAbnormalParkingHistoryCollectionName(CorrectParkingStationRequest request) {
        var parkingStationId = request.getParkingStationId();
        if (isNull(parkingStationId)) {
            log.warn("correctParkingStationTspAbnormalParkingHistoryCollectionName request.parkingStationId is null");
            return;
        }
        var collectionName = request.getTspAbnormalParkingHistoryCollectionName();
        var updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().tspAbnormalParkingHistoryCollectionName(collectionName).build(),
                ParkingStation.class);
        log.info("correctParkingStationTspAbnormalParkingHistoryCollectionName parkingStation {} updateResult {}",
                parkingStationId, updateResult.getMatchedCount());
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.correctParkingStationTspUserVehicleCollectionName, autoDelete = "false"))
    public void correctParkingStationTspUserVehicleCollectionName(CorrectParkingStationRequest request) {
        var parkingStationId = request.getParkingStationId();
        if (isNull(parkingStationId)) {
            log.warn("correctParkingStationTspUserVehicleCollectionName request.parkingStationId is null");
            return;
        }
        var collectionName = request.getTspUserVehicleCollectionName();
        var updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KParkingStation.id).is(parkingStationId)),
                UpdateParkingStation.builder().tspUserVehicleCollectionName(collectionName).build(),
                ParkingStation.class);
        log.info("correctParkingStationTspUserVehicleCollectionName parkingStation {} updateResult {}",
                parkingStationId, updateResult.getMatchedCount());
    }
}
