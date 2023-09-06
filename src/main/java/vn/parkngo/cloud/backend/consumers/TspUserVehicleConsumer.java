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
import vn.parkngo.cloud.backend.constants.*;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleMapTspUserVehicle_EndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.TspMapperUtils;

import java.util.Objects;

@Component
@Slf4j
@Profile("consumer")
public class TspUserVehicleConsumer {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private SimpleMapTspUserVehicle_EndUserAccountRepository simpleMapTspUserVehicleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.CREATED),
            @QueueBinding(value = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.SAVED),
            @QueueBinding(value = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.UPDATED),
    })
    // TODO: if prefetch = 1 is needed
    public void mapToParkingCard(TspUserVehicle userVehicle) {
        try {
            QParkingCard qcard = QParkingCard.parkingCard;
            // FIXME: bui manh truong
            if (userVehicle.getUser() == null) userVehicle.setUser(new TspUser());
            if (userVehicle.getVehicle() == null) userVehicle.setVehicle(new TspVehicle());
            ObjectId parkingStationId = userVehicle.getParking_station_id();
            ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId).orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

            ParkingCard parkingCard = simpleParkingCardRepository.findOne(qcard.tspUserVehicleId.eq(userVehicle.getId())).orElse(new ParkingCard());
            parkingCard.setCode(userVehicle.getUser().getNearcard());

            parkingCard.setParkingStationId(parkingStationId);
            parkingCard.setHeadquarterId(parkingStation.getHeadquarterId());
            parkingCard.setTspUserVehicleId(userVehicle.getId());

            parkingCard.setCustomerPhoneNumber(userVehicle.getUser().getPhone());
            parkingCard.setCustomerFullName(userVehicle.getUser().getFullname());
            parkingCard.setCustomerEmail(userVehicle.getUser().getEmail());

            parkingCard.setParkingVehiclePlateNumber(userVehicle.getVehicle().getPlate());
            parkingCard.setParkingVehicleType(TspMapperUtils.vehicleType.get(userVehicle.getVehicle().getType()));
            parkingCard.setParkingVehicleColor(userVehicle.getVehicle().getColor());
            parkingCard.setParkingVehicleBrand(userVehicle.getVehicle().getBrand());

            if (userVehicle.getTicket() != null) {
                parkingCard.setStartedAt(userVehicle.getTicket().getStart_date() * 1000);
                parkingCard.setExpiredAt(userVehicle.getTicket().getEnd_date() * 1000);
                parkingCard.setActivateStatus(userVehicle.getTicket().getIs_disable() ? ParkingCardActivateStatus.DE_ACTIVATED : ParkingCardActivateStatus.ACTIVATED);
            }

            if (Objects.equals(userVehicle.getIo_status(), "ENTRANCE")) {
                parkingCard.setUsingStatus(ParkingCardUsingStatus.IN_PARKING_STATION);
            } else if (Objects.equals(userVehicle.getIo_status(), "EXIT")) {
                parkingCard.setUsingStatus(ParkingCardUsingStatus.OUT_PARKING_STATION);
            }

            parkingCard.setQrCode(userVehicle.getUser().getQr_code());
            ParkingCard saved = simpleParkingCardRepository.save(parkingCard);

            rabbitTemplate.convertAndSend(NS.PARKING_CARD, RoutingKey.SAVED, saved);
            log.info("mapToParkingCard tsp {} card {}", userVehicle.getId(), saved.getId());
        } catch (Exception e) {
            log.error("", e);
        }
    }

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_END_USER_ACCOUNT, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.CREATED)
    })
    // TODO: if prefetch = 1 is needed
    public void mapToEndUserAccount(TspUserVehicle userVehicle) {
        try {
            // FIXME: bui manh truong
            if (userVehicle.getUser() == null) userVehicle.setUser(new TspUser());
            if (userVehicle.getVehicle() == null) userVehicle.setVehicle(new TspVehicle());
            if (userVehicle.getTicket() == null) userVehicle.setTicket(new TspTicket());
            String phoneNumber = userVehicle.getUser().getPhone();
            if (phoneNumber == null) return;
            EndUserAccount endUserAccount = simpleEndUserAccountRepository.findByPhoneNumber(phoneNumber)
                    .orElseThrow(() -> new NotFoundException(NS.create().endUsers().phoneNumbers(userVehicle.getUser().getPhone())));
            QMapTspUserVehicle_EndUserAccount q = QMapTspUserVehicle_EndUserAccount.mapTspUserVehicle_EndUserAccount;
            MapTspUserVehicle_EndUserAccount map = simpleMapTspUserVehicleEndUserAccountRepository
                    .findOne(q.endUserAccountId.eq(endUserAccount.getId()).and(q.tspUserVehicleId.eq(userVehicle.getId())))
                    .orElse(new MapTspUserVehicle_EndUserAccount());
            map.setTspUserVehicleId(userVehicle.getId());
            map.setEndUserAccountId(endUserAccount.getId());
            map = simpleMapTspUserVehicleEndUserAccountRepository.save(map);
            log.info("mapToEndUserAccount tsp {} map {} user {}",
                    userVehicle.getId(),
                    map.getId(),
                    endUserAccount.getId());
        } catch (NotFoundException e) {
            log.warn("mapToEndUserAccount error not found {}", e.getId());
        } catch (Exception e) {
            log.error("", e);
        }
    }

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.UPDATE_PARKING_CARD_USING_STATUS_FROM_USER_VEHICLE, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.CREATED),
            @QueueBinding(value = @Queue(name = QueueName.UPDATE_PARKING_CARD_USING_STATUS_FROM_USER_VEHICLE, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.UPDATED),
            @QueueBinding(value = @Queue(name = QueueName.UPDATE_PARKING_CARD_USING_STATUS_FROM_USER_VEHICLE, autoDelete = "false"), exchange = @Exchange(name = NS.TSP_USER_VEHICLE), key = RoutingKey.SAVED),
    })
    // TODO: if prefetch = 1 is needed
    public void updateParkingCardUsingStatusFromTspUserVehicle(TspUserVehicle userVehicle) {
        try {
            // FIXME: bui manh truong
//            if (userVehicle.getUser() == null) {
//                log.info("updateParkingCardUsingStatusFromTspUserVehicle {} uv.user is null", userVehicle.getId());
//                return;
//            }
//            if (userVehicle.getVehicle() == null) {
//                log.info("updateParkingCardUsingStatusFromTspUserVehicle {} uv.vehicle is null", userVehicle.getId());
//                return;
//            }
//            QParkingCard qcard = QParkingCard.parkingCard;
//            ParkingCard parkingCard = simpleParkingCardRepository.findOne(qcard.tspUserVehicleId.eq(userVehicle.getId()))
//                    .orElseThrow(() -> new NotFoundException(NameSpace.create().parkingCards().tspUserVehicles(userVehicle.getId())));
//            if (Objects.equals(userVehicle.getIo_status(), "ENTRANCE")) {
//                parkingCard.setUsingStatus(ParkingCardUsingStatus.IN_PARKING_STATION);
//            } else if (Objects.equals(userVehicle.getIo_status(), "EXIT")) {
//                parkingCard.setUsingStatus(ParkingCardUsingStatus.OUT_PARKING_STATION);
//            }
//            ParkingCard saved = simpleParkingCardRepository.save(parkingCard);
//            log.info("updateParkingCardUsingStatusFromTspUserVehicle {} status {} tsp {} io_status {}",
//                    saved.getId(),
//                    parkingCard.getUsingStatus(),
//                    userVehicle.getId(),
//                    userVehicle.getIo_status());
            log.info("updateParkingCardUsingStatusFromTspUserVehicle is migrated to .mapToParkingCard");
        } catch (Exception e) {
            log.error("", e);
        }
    }
}
