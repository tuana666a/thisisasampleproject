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
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryImageRequest;
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryRequest;
import vn.parkngo.cloud.backend.repositories.*;
import vn.parkngo.cloud.backend.utils.TspMapperUtils;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
@Profile("consumer")
public class TspParkingHistoryConsumer {
    @Autowired
    private SimpleTspUserVehicleRepository simpleTspUserVehicleRepository;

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

    @Deprecated
    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY, autoDelete = "false"))
    public void mapToParkingHistory(TspParkingHistory tspParkingHistory) {
        // FIXME: bui manh truong
        try {
            if (tspParkingHistory.getStatus() == null) {
                return;
            }
            QTspUserVehicle quv = QTspUserVehicle.tspUserVehicle;
            QParkingSession qsession = QParkingSession.parkingSession;
            ObjectId parkingStationId = tspParkingHistory.getParking_station_id();
            ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                    .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
            Iterator<ParkingSession> parkingSessionIterator = simpleParkingSessionRepository.findAll(qsession.tspParkingHistoryId.eq(tspParkingHistory.getId())).iterator();
            ParkingSession parkingSession = null;
            int i = 0;
            List<ParkingSession> parkingSessionsToBeDeleted = new LinkedList<>();
            while (parkingSessionIterator.hasNext()) {
                ParkingSession p = parkingSessionIterator.next();
                if (i == 0) {
                    parkingSession = p;
                } else {
                    parkingSessionsToBeDeleted.add(parkingSession);
                }
                i++;
            }
            if (!parkingSessionsToBeDeleted.isEmpty()) {
                log.warn("mapToParkingHistory duplicate parkingSessions {}", parkingSessionsToBeDeleted.stream().map(x -> x.getId()).collect(Collectors.toList()));
            }
            simpleParkingSessionRepository.deleteAll(parkingSessionsToBeDeleted);
            if (parkingSession == null) {
                parkingSession = new ParkingSession();
                parkingSession.setId(new ObjectId());
                parkingSession.setCreatedAt(System.currentTimeMillis());
            }
            MapTspParkingHistoryRequest mapRequest = new MapTspParkingHistoryRequest();
            mapRequest.setTspParkingHistory(tspParkingHistory);
            mapRequest.setParkingStation(parkingStation);
            mapRequest.setParkingSession(parkingSession);
            if (tspParkingHistory.getUv_id() != null) {
                TspUserVehicle tspUserVehicle = simpleTspUserVehicleRepository
                        .findOne(quv.id.eq(tspParkingHistory.getUv_id())
                                .and(quv.parking_station_id.eq(parkingStationId)))
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspUserVehicles(tspParkingHistory.getUv_id())));
                mapRequest.setTspUserVehicle(tspUserVehicle);
            }
            switch (tspParkingHistory.getStatus().toLowerCase()) {
                case "in":
                    mapTspParkingHistoryIn(mapRequest);
                    break;
                case "out":
                    mapTspParkingHistoryOut(mapRequest);
                    break;
                default:
                    log.warn("mapToParkingHistory unknown");
                    break;
            }
        } catch (NotFoundException e) {
            log.warn("mapToParkingHistory {}", e.getId());
        }
    }

    // TODO: update card when upload tsp history (text data), update parking card image when upload tsp parking history image
    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.UPDATE_PARKING_CARD_LAST_IMAGE_FROM_TSP_PARKING_HISTORY, autoDelete = "false"))
    // FIXME: bui manh truong
    public void updateParkingCardLastImage(TspParkingHistory tspParkingHistory) {
        try {
            QParkingCard qcard = QParkingCard.parkingCard;
            // try search by plate
            String reason = NS.create().tspParkingHistories(tspParkingHistory.getId()).tspUserVehicles(tspParkingHistory.getUv_id()).build();
            String uv_id = tspParkingHistory.getUv_id();
            ParkingCard parkingCard = simpleParkingCardRepository.findOne(qcard.tspUserVehicleId.eq(uv_id))
                    .orElseThrow(() -> new NotFoundException(NS.create().parkingCards().tspUserVehicles(uv_id)));
            parkingCard.setLastImageInFileId(tspParkingHistory.getImage_in_file_id());
            parkingCard.setLastImageOutFileId(tspParkingHistory.getImage_out_file_id());
            parkingCard.setLastOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
            parkingCard.setLastOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // TODO: this does map last image and update time in and out of the card
            if (tspParkingHistory.getStatus().equalsIgnoreCase("IN")) {
                parkingCard.setLastUsedAt(tspParkingHistory.getAllowed_in_at() * 1000);
                parkingCard.setLastInAt(tspParkingHistory.getAllowed_in_at() * 1000);
            } else if (tspParkingHistory.getStatus().equalsIgnoreCase("OUT")) {
                parkingCard.setLastUsedAt(tspParkingHistory.getAllowed_out_at() * 1000);
                parkingCard.setLastOutAt(tspParkingHistory.getAllowed_out_at() * 1000);
            }
            simpleParkingCardRepository.save(parkingCard);
            log.info("updateParkingCardLastImage {} {} {}", parkingCard.getId(), tspParkingHistory.getId(), reason);
        } catch (NotFoundException e) {
            log.warn("updateParkingCardLastImage {} not found", e.getId());
        }
    }

    public void mapTspParkingHistoryIn(MapTspParkingHistoryRequest request) {
        try {
            QParkingHistory qhistory = QParkingHistory.parkingHistory;
            TspParkingHistory tspParkingHistory = request.getTspParkingHistory();
            TspUserVehicle tspUserVehicle = request.getTspUserVehicle();
            ParkingSession parkingSession = request.getParkingSession();
            ParkingStation parkingStation = request.getParkingStation();
            ObjectId parkingStationId = parkingStation.getId();
            // init parking history
            ParkingHistory parkingHistory = simpleParkingHistoryRepository
                    .findOne(qhistory.tspParkingHistoryId.eq(tspParkingHistory.getId()).and(qhistory.type.eq(ParkingHistoryType.IN)))
                    .orElseGet(() -> {
                        ParkingHistory h = new ParkingHistory();
                        h.setId(new ObjectId());
                        h.setType(ParkingHistoryType.IN);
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
                    parkingHistory.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
                    parkingHistory.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
                    parkingHistory.setParkingVehicleColor(tspUserVehicle.getVehicle().getColor());
                    parkingHistory.setParkingVehicleBrand(tspUserVehicle.getVehicle().getBrand());
                    parkingHistory.setTspFarCard(tspUserVehicle.getVehicle().getFar_card());
                    // map uv
                    parkingSession.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
                    parkingSession.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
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
            // copy image id
            parkingHistory.setImageInFileId(tspParkingHistory.getImage_in_file_id());
            parkingHistory.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
            parkingHistory.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
            parkingHistory.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // copy image id
            parkingSession.setImageInFileId(tspParkingHistory.getImage_in_file_id());
            parkingSession.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
            parkingSession.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
            parkingSession.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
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

    public void mapTspParkingHistoryOut(MapTspParkingHistoryRequest request) {
        try {
            QParkingHistory qhistory = QParkingHistory.parkingHistory;
            TspParkingHistory tspParkingHistory = request.getTspParkingHistory();
            TspUserVehicle tspUserVehicle = request.getTspUserVehicle();
            ParkingSession parkingSession = request.getParkingSession();
            ParkingStation parkingStation = request.getParkingStation();
            ObjectId parkingStationId = parkingStation.getId();
            // init parking history
            ParkingHistory parkingHistory = simpleParkingHistoryRepository
                    .findOne(qhistory.tspParkingHistoryId.eq(tspParkingHistory.getId()).and(qhistory.type.eq(ParkingHistoryType.OUT)))
                    .orElseGet(() -> {
                        ParkingHistory h = new ParkingHistory();
                        h.setId(new ObjectId());
                        h.setType(ParkingHistoryType.OUT);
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
                    parkingHistory.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
                    parkingHistory.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
                    parkingHistory.setParkingVehicleColor(tspUserVehicle.getVehicle().getColor());
                    parkingHistory.setParkingVehicleBrand(tspUserVehicle.getVehicle().getBrand());
                    parkingHistory.setTspFarCard(tspUserVehicle.getVehicle().getFar_card());
                    // map uv
                    parkingSession.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
                    parkingSession.setParkingVehicleType(TspMapperUtils.vehicleType.get(tspUserVehicle.getVehicle().getType()));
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
            // copy image id
            parkingHistory.setImageInFileId(tspParkingHistory.getImage_in_file_id());
            parkingHistory.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
            parkingHistory.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
            parkingHistory.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // copy image id
            parkingSession.setImageInFileId(tspParkingHistory.getImage_in_file_id());
            parkingSession.setImageOutFileId(tspParkingHistory.getImage_out_file_id());
            parkingSession.setOverviewImageInFileId(tspParkingHistory.getOverview_image_in_file_id());
            parkingSession.setOverviewImageOutFileId(tspParkingHistory.getOverview_image_out_file_id());
            // save
            ParkingHistory savedParkingHistory = simpleParkingHistoryRepository.save(parkingHistory);
            ParkingSession savedParkingSession = simpleParkingSessionRepository.save(parkingSession);
            log.info("tsp {} {} to history {} session {}",
                    tspParkingHistory.getId(),
                    tspParkingHistory.getStatus(),
                    savedParkingHistory.getId(),
                    savedParkingSession.getId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Deprecated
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

    @Deprecated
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

    @Deprecated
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

    @Deprecated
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
