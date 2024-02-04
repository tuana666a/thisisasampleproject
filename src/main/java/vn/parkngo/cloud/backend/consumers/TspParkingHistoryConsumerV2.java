package vn.parkngo.cloud.backend.consumers;

import com.mongodb.client.result.UpdateResult;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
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
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingHistoryType;
import vn.parkngo.cloud.backend.constants.ParkingSessionStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.ManyMessage2;
import vn.parkngo.cloud.backend.payloads.SyncTspParkingHistoryRequest;
import vn.parkngo.cloud.backend.payloads.TspParkingHistory;
import vn.parkngo.cloud.backend.payloads.TspUserVehicle;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.Q;
import vn.parkngo.cloud.backend.utils.TspUtils;

import java.util.Optional;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class TspParkingHistoryConsumerV2 {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired TspUtils tspUtils;

    @Builder
    @Getter
    @Setter
    private static class MapArgs {
        private TspParkingHistory tspParkingHistory;
        private TspUserVehicle tspUserVehicle;
        private ParkingSession parkingSession;
        private ParkingStation parkingStation;
        private ParkingHistory parkingHistory;
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY_V2, autoDelete = "false"))
    public void mapToParkingHistory(ManyMessage2<SyncTspParkingHistoryRequest> message) {
        String parkingStationId = message.getParkingStationId();
        ParkingStation parkingStation = mongoTemplate.findOne(Q.id(parkingStationId), ParkingStation.class);
        if (isNull(parkingStation)) {
            log.warn("mapToParkingHistory parking-station {} not found", parkingStationId);
            return;
        }
        for (SyncTspParkingHistoryRequest request : message.getData()) {
            // FIXME: bui manh truong
            TspParkingHistory history = request.getHistory();
            TspUserVehicle uv = request.getUv();
            if (isNull(uv) || isNull(history)) {
                log.warn("mapToParkingHistory uv {} or history {} is null", uv, history);
                continue;
            }
            try {
                String historyStatus = history.getStatus();
                if (historyStatus == null) {
                    // FIXME: ignore ?
                    continue;
                }
                // TODO: scan for duplicate map parking sessions
                MapTspParkingHistoryParkingSession mapSession = mongoTemplate.findOne(new Query(
                        Criteria.where(UpdateMapTspParkingHistoryParkingSession.tspParkingHistoryId).is(history.getId())
                ), MapTspParkingHistoryParkingSession.class);
                ParkingSession parkingSession;
                if (isNull(mapSession)) {
                    parkingSession = new ParkingSession();
                    // parkingSession.setParkingStationId(parkingStationId); // is set later in the map function
                    parkingSession.setCreatedAt(System.currentTimeMillis());
                    mapSession = new MapTspParkingHistoryParkingSession();
                    mapSession.setParkingStationId(parkingStationId);
                    mapSession.setTspParkingHistoryId(history.getId());
                    mapSession.setParkingSessionId(parkingSession.getId());
                    // mongoTemplate.save(parkingSession); // will be saved at the end of this function
                    mongoTemplate.save(mapSession);
                } else {
                    String parkingSessionId = mapSession.getParkingSessionId();
                    parkingSession = Optional.ofNullable(mongoTemplate.findOne(Q.id(parkingSessionId), ParkingSession.class))
                            .orElseThrow(() -> new NotFoundException(NS.create().parkingSessions(parkingSessionId)));
                }
                ParkingHistory parkingHistory;
                // TODO: scan for duplicate mapping between tsp parking history and parking history
                String historyStatusLowerCase = historyStatus.toLowerCase();
                switch (historyStatusLowerCase) {
                    case "in":
                        MapTspParkingHistoryParkingHistory mapHistoryIn = mongoTemplate.findOne(new Query(
                                Criteria.where(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryId).is(history.getId())
                                        .and(UpdateMapTspParkingHistoryParkingHistory.parkingStationId).is(parkingStationId)
                                        .and(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryType).is(historyStatusLowerCase)
                        ), MapTspParkingHistoryParkingHistory.class);
                        if (isNull(mapHistoryIn)) {
                            parkingHistory = new ParkingHistory();
                            mapHistoryIn = new MapTspParkingHistoryParkingHistory();
                            mapHistoryIn.setTspParkingHistoryId(history.getId());
                            mapHistoryIn.setParkingStationId(parkingStationId);
                            mapHistoryIn.setTspParkingHistoryType(historyStatusLowerCase);
                            mapHistoryIn.setParkingHistoryId(parkingHistory.getId());
                            mongoTemplate.save(mapHistoryIn);
                        } else {
                            String parkingHistoryId = mapHistoryIn.getParkingHistoryId();
                            parkingHistory = Optional.ofNullable(mongoTemplate.findOne(Q.id(parkingHistoryId), ParkingHistory.class))
                                    .orElseThrow(() -> new NotFoundException(NS.create().parkingHistories(parkingHistoryId)));
                        }
                        mapTspParkingHistoryIn(MapArgs.builder()
                                .tspParkingHistory(history)
                                .tspUserVehicle(uv)
                                .parkingSession(parkingSession)
                                .parkingStation(parkingStation)
                                .parkingHistory(parkingHistory)
                                .build());
                        break;
                    case "out":
                        MapTspParkingHistoryParkingHistory mapHistoryOut = mongoTemplate.findOne(new Query(
                                Criteria.where(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryId).is(history.getId())
                                        .and(UpdateMapTspParkingHistoryParkingHistory.parkingStationId).is(parkingStationId)
                                        .and(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryType).is(historyStatusLowerCase)
                        ), MapTspParkingHistoryParkingHistory.class);
                        if (isNull(mapHistoryOut)) {
                            parkingHistory = new ParkingHistory();
                            mapHistoryOut = new MapTspParkingHistoryParkingHistory();
                            mapHistoryOut.setTspParkingHistoryId(history.getId());
                            mapHistoryOut.setParkingStationId(parkingStationId);
                            mapHistoryOut.setTspParkingHistoryType(historyStatusLowerCase);
                            mapHistoryOut.setParkingHistoryId(parkingHistory.getId());
                            mongoTemplate.save(mapHistoryOut);
                        } else {
                            String parkingHistoryId = mapHistoryOut.getParkingHistoryId();
                            parkingHistory = Optional.ofNullable(mongoTemplate.findOne(Q.id(parkingHistoryId), ParkingHistory.class))
                                    .orElseThrow(() -> new NotFoundException(NS.create().parkingHistories(parkingHistoryId)));
                        }
                        mapTspParkingHistoryOut(MapArgs.builder()
                                .tspParkingHistory(history)
                                .tspUserVehicle(uv)
                                .parkingSession(parkingSession)
                                .parkingStation(parkingStation)
                                .parkingHistory(parkingHistory)
                                .build());
                        break;
                    default:
                        log.warn("mapToParkingHistory unknown {}", historyStatus);
                        continue;
                }
                ParkingHistory savedParkingHistory = mongoTemplate.save(parkingHistory);
                ParkingSession savedParkingSession = mongoTemplate.save(parkingSession);
                log.info("tsp {} {} to history {} session {}",
                        history.getId(),
                        historyStatus,
                        savedParkingHistory.getId(),
                        savedParkingSession.getId());
            } catch (NotFoundException e) {
                log.warn("mapToParkingHistory {}", e.getId());
            }
        }
    }

    private void mapTspParkingHistoryIn(MapArgs args) {
        TspParkingHistory tspParkingHistory = args.getTspParkingHistory();
        TspUserVehicle tspUserVehicle = args.getTspUserVehicle();
        ParkingSession parkingSession = args.getParkingSession();
        ParkingStation parkingStation = args.getParkingStation();
        ParkingHistory parkingHistory = args.getParkingHistory();
        String parkingStationId = parkingStation.getId();
        // init parking history
        parkingHistory.setType(ParkingHistoryType.IN);
        parkingHistory.setRelatedParkingHistoryId(parkingSession.getParkingHistoryOutId());
        parkingHistory.setParkingSessionId(parkingSession.getId());
        parkingHistory.setCreatedAt(Optional.ofNullable(tspParkingHistory.getAllowed_in_at()).orElse(0L) * 1000);
        // init parking session
        parkingSession.setParkingHistoryInId(parkingHistory.getId());
        parkingSession.setStatus(ParkingSessionStatus.IN);
        parkingSession.setInAt(Optional.ofNullable(tspParkingHistory.getAllowed_in_at()).orElse(0L) * 1000);
        parkingSession.setOutAt(Optional.ofNullable(tspParkingHistory.getAllowed_out_at()).orElse(0L) * 1000);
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
        parkingHistory.setMoney(tspParkingHistory.getMoney());
        parkingHistory.setTspWarningInMessage(tspParkingHistory.getWarning_in());
        parkingHistory.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
        // map metadata
        parkingSession.setMoney(tspParkingHistory.getMoney());
        parkingSession.setTspWarningInMessage(tspParkingHistory.getWarning_in());
        parkingSession.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
        // map tsp user vehicle
        parkingHistory.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
        parkingSession.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
        if (isNull(tspUserVehicle)) {
            return;
        }
        if (tspUserVehicle.getVehicle() != null) {
            // map uv
            parkingHistory.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
            parkingHistory.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
            parkingHistory.setParkingVehicleColor(tspUserVehicle.getVehicle().getColor());
            parkingHistory.setParkingVehicleBrand(tspUserVehicle.getVehicle().getBrand());
            parkingHistory.setTspFarCard(tspUserVehicle.getVehicle().getFar_card());
            // map uv
            parkingSession.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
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

    private void mapTspParkingHistoryOut(MapArgs args) {
        TspParkingHistory tspParkingHistory = args.getTspParkingHistory();
        TspUserVehicle tspUserVehicle = args.getTspUserVehicle();
        ParkingSession parkingSession = args.getParkingSession();
        ParkingStation parkingStation = args.getParkingStation();
        ParkingHistory parkingHistory = args.getParkingHistory();
        String parkingStationId = parkingStation.getId();
        // init parking history
        parkingHistory.setType(ParkingHistoryType.OUT);
        parkingHistory.setRelatedParkingHistoryId(parkingSession.getParkingHistoryInId());
        parkingHistory.setParkingSessionId(parkingSession.getId());
        parkingHistory.setCreatedAt(Optional.ofNullable(tspParkingHistory.getAllowed_out_at()).orElse(0L) * 1000);
        // init parking session
        parkingSession.setParkingHistoryOutId(parkingHistory.getId());
        parkingSession.setStatus(ParkingSessionStatus.OUT);
        parkingSession.setInAt(Optional.ofNullable(tspParkingHistory.getAllowed_in_at()).orElse(0L) * 1000);
        parkingSession.setOutAt(Optional.ofNullable(tspParkingHistory.getAllowed_out_at()).orElse(0L) * 1000);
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
        parkingHistory.setMoney(tspParkingHistory.getMoney());
        parkingHistory.setTspWarningInMessage(tspParkingHistory.getWarning_in());
        parkingHistory.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
        // map metadata
        parkingSession.setMoney(tspParkingHistory.getMoney());
        parkingSession.setTspWarningInMessage(tspParkingHistory.getWarning_in());
        parkingSession.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
        // map tsp user vehicle
        parkingHistory.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
        parkingSession.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
        if (isNull(tspUserVehicle)) {
            return;
        }
        if (tspUserVehicle.getVehicle() != null) {
            // map uv
            parkingHistory.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
            parkingHistory.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
            parkingHistory.setParkingVehicleColor(tspUserVehicle.getVehicle().getColor());
            parkingHistory.setParkingVehicleBrand(tspUserVehicle.getVehicle().getBrand());
            parkingHistory.setTspFarCard(tspUserVehicle.getVehicle().getFar_card());
            // map uv
            parkingSession.setParkingVehicleType(tspUtils.getMapVehicleType().get(tspUserVehicle.getVehicle().getType()));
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

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_IMAGE, autoDelete = "false"))
    public void mapImage(TspUpstreamOpLogParkingHistoryImage message) {
        // FIXME: there are chances that the image is uploaded before the history is created,
        //  so ignore it, consider that uploading image is not success
        String tspParkingHistoryId = message.getTspParkingHistoryId();
        String parkingStationId = message.getParkingStationId();

        MapTspParkingHistoryParkingHistory mapHistoryIn = mongoTemplate.findOne(new Query(
                Criteria.where(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryId).is(tspParkingHistoryId)
                        .and(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryType).is("in")
                        .and(UpdateMapTspParkingHistoryParkingHistory.parkingStationId).is(parkingStationId)
        ), MapTspParkingHistoryParkingHistory.class);
        if (!isNull(mapHistoryIn)) {
            Update update = new Update();
            UpdateParkingHistory.imageInFileIdIfNotNull(update, message.getImageInFileId());
            UpdateParkingHistory.overviewImageInFileIdIfNotNull(update, message.getOverviewImageInFileId());
            UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(mapHistoryIn.getParkingHistoryId()), update, ParkingHistory.class);
            // TODO: check update result
        }

        MapTspParkingHistoryParkingHistory mapHistoryOut = mongoTemplate.findOne(new Query(
                Criteria.where(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryId).is(tspParkingHistoryId)
                        .and(UpdateMapTspParkingHistoryParkingHistory.tspParkingHistoryType).is("out")
                        .and(UpdateMapTspParkingHistoryParkingHistory.parkingStationId).is(parkingStationId)
        ), MapTspParkingHistoryParkingHistory.class);
        if (!isNull(mapHistoryOut)) {
            Update update = new Update();
            UpdateParkingHistory.imageOutFileIdIfNotNull(update, message.getImageOutFileId());
            UpdateParkingHistory.overviewImageOutFileIdIfNotNull(update, message.getOverviewImageOutFileId());
            UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(mapHistoryOut.getParkingHistoryId()),
                    update,
                    ParkingHistory.class);
            // TODO: check update result
        }

        MapTspParkingHistoryParkingSession mapSession = mongoTemplate.findOne(new Query(
                Criteria.where(UpdateMapTspParkingHistoryParkingSession.tspParkingHistoryId).is(tspParkingHistoryId)
                        .and(UpdateMapTspParkingHistoryParkingSession.parkingStationId).is(parkingStationId)
        ), MapTspParkingHistoryParkingSession.class);
        if (!isNull(mapSession)) {
            Update update = new Update();
            UpdateParkingSession.imageInFileIdIfNotNull(update, message.getImageInFileId());
            UpdateParkingSession.imageOutFileIdIfNotNull(update, message.getImageOutFileId());
            UpdateParkingSession.overviewImageInFileIdIfNotNull(update, message.getOverviewImageInFileId());
            UpdateParkingSession.overviewImageOutFileIdIfNotNull(update, message.getOverviewImageOutFileId());
            UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(UpdateParkingSession.tspParkingHistoryId).is(tspParkingHistoryId)
                            .and(UpdateParkingSession.parkingStationId).is(parkingStationId)),
                    update,
                    ParkingSession.class);
            // TODO: check update result
        }
        log.info("mapImage {}", message.getTspParkingHistoryId());
    }
}
