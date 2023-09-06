package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryRequest;
import vn.parkngo.cloud.backend.repositories.*;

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

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_PARKING_HISTORY), key = RoutingKey.CREATED),
            @QueueBinding(value = @Queue(name = QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_PARKING_HISTORY), key = RoutingKey.SAVED)
    })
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
            if (parkingSessionsToBeDeleted.size() != 0) {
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
            rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY + "-" + tspParkingHistory.getStatus().toLowerCase(), mapRequest);
        } catch (NotFoundException e) {
            log.warn("mapToParkingHistory {}", e.getId());
        }
    }

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.UPDATE_PARKING_CARD_LAST_IMAGE_FROM_TSP_PARKING_HISTORY, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_PARKING_HISTORY), key = RoutingKey.CREATED),
            @QueueBinding(value = @Queue(name = QueueName.UPDATE_PARKING_CARD_LAST_IMAGE_FROM_TSP_PARKING_HISTORY, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_PARKING_HISTORY), key = RoutingKey.SAVED)
    })
    // FIXME: bui manh truong
    // TODO: this does map last image and update time in and out of the card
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
}
