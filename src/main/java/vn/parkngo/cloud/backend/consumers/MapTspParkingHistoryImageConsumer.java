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
import vn.parkngo.cloud.backend.models.*;
import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class MapTspParkingHistoryImageConsumer {
    private @Autowired MongoTemplate mongoTemplate;

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.mapTspParkingHistoryImage, autoDelete = "false"))
    public void mapTspParkingHistoryImage(TspParkingHistory tspParkingHistory) {
        // FIXME: there is chance that image is uploaded before the history is created,
        // Ignore it, uploading image will return error when the image was pushed
        // So in theory when this code is run, the mapping should be done already
        var tspParkingHistoryId = tspParkingHistory.getId();
        var parkingStationId = tspParkingHistory.getParkingStationId();
        var updatedParkingSession = 0L;
        var updatedParkingHistoryIn = 0L;
        var updatedParkingHistoryOut = 0L;

        if (!isNull(tspParkingHistory.getParkingSessionId())) {
            var updateResult = mongoTemplate.updateFirst(new Query(
                    Criteria.where(KParkingSession.id).is(tspParkingHistory.getParkingSessionId())),
                    UpdateParkingSession.builder()
                            .imageInFileIdIfNotNull(tspParkingHistory.getImageInFileId())
                            .imageOutFileIdIfNotNull(tspParkingHistory.getImageOutFileId())
                            .overviewImageInFileIdIfNotNull(tspParkingHistory.getOverviewImageInFileId())
                            .overviewImageOutFileIdIfNotNull(tspParkingHistory.getOverviewImageOutFileId())
                            .build(),
                    ParkingSession.class);
            updatedParkingSession = updateResult.getMatchedCount();
        }

        if (!isNull(tspParkingHistory.getParkingHistoryInId())) {
            var updateResult = mongoTemplate.updateFirst(new Query(
                    Criteria.where(KParkingHistory.id).is(tspParkingHistory.getParkingHistoryInId())),
                    UpdateParkingHistory.builder()
                            .imageInFileIdIfNotNull(tspParkingHistory.getImageInFileId())
                            .overviewImageInFileIdIfNotNull(tspParkingHistory.getOverviewImageInFileId())
                            .build(),
                    ParkingHistory.class);
            updatedParkingHistoryIn = updateResult.getMatchedCount();
        }

        if (!isNull(tspParkingHistory.getParkingHistoryOutId())) {
            var updateResult = mongoTemplate.updateFirst(new Query(
                    Criteria.where(KParkingHistory.id).is(tspParkingHistory.getParkingHistoryOutId())),
                    UpdateParkingHistory.builder()
                            .imageOutFileIdIfNotNull(tspParkingHistory.getImageOutFileId())
                            .overviewImageOutFileIdIfNotNull(tspParkingHistory.getOverviewImageOutFileId())
                            .build(),
                    ParkingHistory.class);
            updatedParkingHistoryOut = updateResult.getMatchedCount();
        }

        log.info("mapTspParkingHistoryImage parkingStation {} tspHistory {} session {} in {} out {}",
                parkingStationId,
                tspParkingHistoryId,
                updatedParkingSession,
                updatedParkingHistoryIn,
                updatedParkingHistoryOut);
    }
}
