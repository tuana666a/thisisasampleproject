package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingSession;
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryImageRequest;

@Component
@Slf4j
@Profile("consumer")
public class MapTspParkingHistoryImageConsumer {

    @Autowired
    private MongoTemplate mongoTemplate;

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_IMAGE_IN, autoDelete = "false"))
    public void mapImageIn(MapTspParkingHistoryImageRequest request) {
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId()).and("tspParkingHistoryStatus").is("in")),
                Update.update("imageInFileId", request.getImageInFileId()),
                ParkingHistory.class);
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId())),
                Update.update("imageInFileId", request.getImageInFileId()),
                ParkingSession.class);
        log.info("mapImageIn {} file {}", request.getTspParkingHistoryId(), request.getImageInFileId());
    }

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_IMAGE_OUT, autoDelete = "false"))
    public void mapImageOut(MapTspParkingHistoryImageRequest request) {
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId()).and("tspParkingHistoryStatus").is("out")),
                Update.update("imageOutFileId", request.getImageOutFileId()),
                ParkingHistory.class);
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId())),
                Update.update("imageOutFileId", request.getImageOutFileId()),
                ParkingSession.class);
        log.info("mapImageOut {} file {}", request.getTspParkingHistoryId(), request.getImageOutFileId());
    }

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_OVERVIEW_IMAGE_IN, autoDelete = "false"))
    public void mapOverviewImageIn(MapTspParkingHistoryImageRequest request) {
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId()).and("tspParkingHistoryStatus").is("in")),
                Update.update("overviewImageInFileId", request.getOverviewImageInFileId()),
                ParkingHistory.class);
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId())),
                Update.update("overviewImageInFileId", request.getOverviewImageInFileId()),
                ParkingSession.class);
        log.info("mapOverviewImageIn {} file {}", request.getTspParkingHistoryId(), request.getOverviewImageInFileId());
    }

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_OVERVIEW_IMAGE_OUT, autoDelete = "false"))
    public void mapOverviewImageOut(MapTspParkingHistoryImageRequest request) {
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId()).and("tspParkingHistoryStatus").is("in")),
                Update.update("overviewImageOutFileId", request.getOverviewImageOutFileId()),
                ParkingHistory.class);
        mongoTemplate.upsert(new Query(Criteria.where("tspParkingHistoryId").is(request.getTspParkingHistoryId())),
                Update.update("overviewImageOutFileId", request.getOverviewImageOutFileId()),
                ParkingSession.class);
        log.info("mapOverviewImageOut {} file {}", request.getTspParkingHistoryId(), request.getOverviewImageOutFileId());
    }
}
