package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingHistoryRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingSessionRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.TspUtils;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class TspParkingHistoryConsumerV2 {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingHistoryRepository simpleParkingHistoryRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingSessionRepository simpleParkingSessionRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired TspUtils tspUtils;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY_V2, autoDelete = "false"))
    public void mapToParkingHistory(ManyMessage2<SyncTspParkingHistoryRequest> message) {
        ObjectId parkingStationId = message.getParkingStationId();
        for (SyncTspParkingHistoryRequest request : message.getData()) {
            // FIXME: bui manh truong
            TspParkingHistory history = request.getHistory();
            TspUserVehicle uv = request.getUv();
            if (isNull(uv) || isNull(history)) {
                log.warn("mapToParkingHistory uv {} or history {} is null", uv, history);
                continue;
            }
            try {
                if (history.getStatus() == null) return; // FIXME: ignore ?
                ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
                List<ParkingSession> parkingSessions = mongoTemplate.find(new Query(Criteria.where(UpdateParkingSession.tspParkingHistoryId).is(history.getId())), ParkingSession.class);
                ParkingSession parkingSession;
                switch (parkingSessions.size()) {
                    case 0:
                        parkingSession = new ParkingSession();
                        parkingSession.setId(new ObjectId());
                        parkingSession.setParkingStationId(parkingStationId);
                        parkingSession.setCreatedAt(System.currentTimeMillis());
                        break;
                    case 1:
                        parkingSession = parkingSessions.get(0);
                        break;
                    default: // >= 2
                        // TODO: maybe this should be put to a task system that will be scheduled to run in example: 5 minutes
                        //  or just consider it as a report of duplicate data in the db
                        List<ParkingSession> duplicateParkingSessions = parkingSessions.subList(1, parkingSessions.size() - 1);
                        if (!duplicateParkingSessions.isEmpty()) {
                            log.warn("mapToParkingHistory duplicate parkingSessions {}", duplicateParkingSessions.stream().map(x -> x.getId()).collect(Collectors.toList()));
                            simpleParkingSessionRepository.deleteAll(duplicateParkingSessions);
                        }
                        parkingSession = parkingSessions.get(0);
                        break;
                }
                switch (history.getStatus().toLowerCase()) {
                    case "in":
                        mapTspParkingHistoryIn(history, uv, parkingSession, parkingStation);
                        break;
                    case "out":
                        mapTspParkingHistoryOut(history, uv, parkingSession, parkingStation);
                        break;
                    default:
                        log.warn("mapToParkingHistory unknown");
                        break;
                }
            } catch (NotFoundException e) {
                log.warn("mapToParkingHistory {}", e.getId());
            }
        }
    }

    public void mapTspParkingHistoryIn(TspParkingHistory tspParkingHistory, TspUserVehicle tspUserVehicle, ParkingSession parkingSession, ParkingStation parkingStation) {
        try {
            QParkingHistory qhistory = QParkingHistory.parkingHistory;
            ObjectId parkingStationId = parkingStation.getId();
            // init parking history
            ParkingHistory parkingHistory = simpleParkingHistoryRepository
                    .findOne(qhistory.tspParkingHistoryId.eq(tspParkingHistory.getId()).and(qhistory.type.eq(ParkingHistoryType.IN)))
                    .orElseGet(() -> {
                        ParkingHistory h = new ParkingHistory();
                        h.setId(new ObjectId());
                        h.setType(ParkingHistoryType.IN);
                        h.setParkingStationId(parkingStationId);
                        if (tspParkingHistory.getAllowed_in_at() != null) {
                            h.setCreatedAt(tspParkingHistory.getAllowed_in_at() * 1000);
                        }
                        return h;
                    });
            // complete parking history
            parkingHistory.setTspParkingHistoryId(tspParkingHistory.getId());
            parkingHistory.setTspParkingHistoryStatus(tspParkingHistory.getStatus().toLowerCase());
            parkingHistory.setRelatedParkingHistoryId(parkingSession.getParkingHistoryOutId());
            parkingHistory.setParkingSessionId(parkingSession.getId());
            // complete parking session
            parkingSession.setTspParkingHistoryId(tspParkingHistory.getId());
            parkingSession.setParkingHistoryInId(parkingHistory.getId());
            parkingSession.setStatus(ParkingSessionStatus.IN);
            if (tspParkingHistory.getAllowed_in_at() != null) {
                parkingSession.setInAt(tspParkingHistory.getAllowed_in_at() * 1000);
            }
            if (tspParkingHistory.getAllowed_out_at() != null) {
                parkingSession.setOutAt(tspParkingHistory.getAllowed_out_at() * 1000);
            }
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
            // map tsp user vehicle
            parkingHistory.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
            parkingSession.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
            if (tspUserVehicle != null) {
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
            // map metadata
            parkingHistory.setMoney(tspParkingHistory.getMoney());
            parkingHistory.setTspWarningInMessage(tspParkingHistory.getWarning_in());
            parkingHistory.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
            // map metadata
            parkingSession.setTspParkingHistoryId(tspParkingHistory.getId());
            parkingSession.setMoney(tspParkingHistory.getMoney());
            parkingSession.setTspWarningInMessage(tspParkingHistory.getWarning_in());
            parkingSession.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
            // copy image id // FIXME: this method only map property's values, image will be mapped on other queue
//            parkingHistory.setImageInFileId(tspParkingHistory.getImage_in_file_id());
//            parkingHistory.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
//            parkingHistory.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
//            parkingHistory.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // copy image id // FIXME: this method only map property's values, image will be mapped on other queue
//            parkingSession.setImageInFileId(tspParkingHistory.getImage_in_file_id());
//            parkingSession.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
//            parkingSession.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
//            parkingSession.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // save
            ParkingHistory savedParkingHistory = simpleParkingHistoryRepository.save(parkingHistory);
            ParkingSession savedParkingSession = simpleParkingSessionRepository.save(parkingSession);
            log.info("tsp {} {} to history {} session {}",
                    tspParkingHistory.getId(),
                    tspParkingHistory.getStatus(),
                    savedParkingHistory.getId(),
                    savedParkingSession.getId());
        } catch (Exception e) {
            log.error("", e);
        }
    }

    public void mapTspParkingHistoryOut(TspParkingHistory tspParkingHistory, TspUserVehicle tspUserVehicle, ParkingSession parkingSession, ParkingStation parkingStation) {
        try {
            QParkingHistory qhistory = QParkingHistory.parkingHistory;
            ObjectId parkingStationId = parkingStation.getId();
            // init parking history
            ParkingHistory parkingHistory = simpleParkingHistoryRepository
                    .findOne(qhistory.tspParkingHistoryId.eq(tspParkingHistory.getId()).and(qhistory.type.eq(ParkingHistoryType.OUT)))
                    .orElseGet(() -> {
                        ParkingHistory h = new ParkingHistory();
                        h.setId(new ObjectId());
                        h.setType(ParkingHistoryType.OUT);
                        h.setParkingStationId(parkingStationId);
                        if (tspParkingHistory.getAllowed_out_at() != null) {
                            h.setCreatedAt(tspParkingHistory.getAllowed_out_at() * 1000);
                        }
                        return h;
                    });
            // complete parking history
            parkingHistory.setTspParkingHistoryId(tspParkingHistory.getId());
            parkingHistory.setTspParkingHistoryStatus(tspParkingHistory.getStatus().toLowerCase());
            parkingHistory.setRelatedParkingHistoryId(parkingSession.getParkingHistoryInId());
            parkingHistory.setParkingSessionId(parkingSession.getId());
            // complete parking session
            parkingSession.setTspParkingHistoryId(tspParkingHistory.getId());
            parkingSession.setParkingHistoryOutId(parkingHistory.getId());
            parkingSession.setStatus(ParkingSessionStatus.OUT);
            if (tspParkingHistory.getAllowed_in_at() != null) {
                parkingSession.setInAt(tspParkingHistory.getAllowed_in_at() * 1000);
            }
            if (tspParkingHistory.getAllowed_out_at() != null) {
                parkingSession.setOutAt(tspParkingHistory.getAllowed_out_at() * 1000);
            }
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
            // map tsp user vehicle
            parkingHistory.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
            parkingSession.setParkingVehiclePlateNumber(tspParkingHistory.getPlate());
            if (tspUserVehicle != null) {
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
            // map metadata
            parkingHistory.setMoney(tspParkingHistory.getMoney());
            parkingHistory.setTspWarningInMessage(tspParkingHistory.getWarning_in());
            parkingHistory.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
            // map metadata
            parkingSession.setTspParkingHistoryId(tspParkingHistory.getId());
            parkingSession.setMoney(tspParkingHistory.getMoney());
            parkingSession.setTspWarningInMessage(tspParkingHistory.getWarning_in());
            parkingSession.setTspWarningOutMessage(tspParkingHistory.getWarning_out());
            // copy image id // FIXME: in other queue
//            parkingHistory.setImageInFileId(tspParkingHistory.getImage_in_file_id());
//            parkingHistory.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
//            parkingHistory.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
//            parkingHistory.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // copy image id // FIXME: in other queue
//            parkingSession.setImageInFileId(tspParkingHistory.getImage_in_file_id());
//            parkingSession.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
//            parkingSession.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
//            parkingSession.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // save
            ParkingHistory savedParkingHistory = simpleParkingHistoryRepository.save(parkingHistory);
            ParkingSession savedParkingSession = simpleParkingSessionRepository.save(parkingSession);
            log.info("tsp {} {} to history {} session {}",
                    tspParkingHistory.getId(),
                    tspParkingHistory.getStatus(),
                    savedParkingHistory.getId(),
                    savedParkingSession.getId());
        } catch (Exception e) {
            log.error("", e);
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_IMAGE, autoDelete = "false"))
    public void mapImage(TspUpstreamOpLogParkingHistoryImage message) {
        String parkingHistoryId = message.getTspParkingHistoryId();
        ObjectId parkingStationId = message.getParkingStationId();
        Update uphIn = new Update();
        Update uphOut = new Update();
        Update ups = new Update();
        Query qphIn = new Query(Criteria.where(UpdateParkingHistory.tspParkingHistoryId).is(parkingHistoryId)
                .and(UpdateParkingHistory.tspParkingHistoryStatus).is("in")
                .and(UpdateParkingHistory.parkingStationId).is(parkingStationId)
                .and(UpdateParkingHistory.type).is(ParkingHistoryType.IN));
        Query qphOut = new Query(Criteria.where(UpdateParkingHistory.tspParkingHistoryId).is(parkingHistoryId)
                .and(UpdateParkingHistory.tspParkingHistoryStatus).is("out")
                .and(UpdateParkingHistory.parkingStationId).is(parkingStationId)
                .and(UpdateParkingHistory.type).is(ParkingHistoryType.OUT));
        Query qps = new Query(Criteria.where(UpdateParkingSession.tspParkingHistoryId).is(parkingHistoryId)
                .and(UpdateParkingSession.parkingStationId).is(parkingStationId));

        UpdateParkingHistory.imageInFileIdIfNotNull(uphIn, message.getImageInFileId());
        UpdateParkingHistory.overviewImageInFileIdIfNotNull(uphIn, message.getOverviewImageInFileId());

        UpdateParkingHistory.imageOutFileIdIfNotNull(uphOut, message.getImageOutFileId());
        UpdateParkingHistory.overviewImageOutFileIdIfNotNull(uphOut, message.getOverviewImageOutFileId());

        UpdateParkingSession.imageInFileIdIfNotNull(ups, message.getImageInFileId());
        UpdateParkingSession.imageOutFileIdIfNotNull(ups, message.getImageOutFileId());
        UpdateParkingSession.overviewImageInFileIdIfNotNull(ups, message.getOverviewImageInFileId());
        UpdateParkingSession.overviewImageOutFileIdIfNotNull(ups, message.getOverviewImageOutFileId());

        mongoTemplate.upsert(qphIn, uphIn, ParkingHistory.class);
        mongoTemplate.upsert(qphOut, uphOut, ParkingHistory.class);
        mongoTemplate.upsert(qps, ups, ParkingSession.class);
        log.info("mapImage {}", message.getTspParkingHistoryId());
    }
}
