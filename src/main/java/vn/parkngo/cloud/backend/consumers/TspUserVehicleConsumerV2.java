package vn.parkngo.cloud.backend.consumers;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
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
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardUsingStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.Q;
import vn.parkngo.cloud.backend.utils.TspUtils;

import java.util.Objects;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class TspUserVehicleConsumerV2 {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired TspUtils tspUtils;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD_V2, autoDelete = "false"))
    public void mapToParkingCardV2(ManyMessage2<Object> message) {
        String parkingStationId = message.getParkingStationId();
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) {
            log.warn("mapToParkingCardV2 parking-station {} not found", parkingStationId);
            return;
        }
        ObjectMapper objectMapper = new ObjectMapper();
        for (Object x : message.getData()) {
            TspUserVehicle userVehicle = objectMapper.convertValue(x, TspUserVehicle.class);
            // FIXME: bui manh truong
            if (userVehicle.getUser() == null) userVehicle.setUser(new TspUser());
            if (userVehicle.getVehicle() == null) userVehicle.setVehicle(new TspVehicle());
            // TODO: scan for duplicate tsp user vehicle and parking card mapping
            String uvId = userVehicle.getId();
            MapTspUserVehicleParkingCard mapCard = mongoTemplate.findOne(new Query(
                    Criteria.where(UpdateMapTspUserVehicleParkingCard.tspUserVehicleId).is(uvId)
                            .and(UpdateMapTspUserVehicleParkingCard.parkingStationId).is(parkingStationId)
            ), MapTspUserVehicleParkingCard.class);
            String parkingCardId;
            if (isNull(mapCard)) {
                // need to manually create parking card instead of upsert is because of custom id generation
                ParkingCard parkingCard = new ParkingCard();
                parkingCardId = parkingCard.getId();
                parkingCard.setCode(userVehicle.getUser().getNearcard());

                parkingCard.setParkingStationId(parkingStationId);
                parkingCard.setHeadquarterId(parkingStation.getHeadquarterId());

                parkingCard.setCustomerPhoneNumber(userVehicle.getUser().getPhone());
                parkingCard.setCustomerFullName(userVehicle.getUser().getFullname());
                parkingCard.setCustomerEmail(userVehicle.getUser().getEmail());

                parkingCard.setParkingVehiclePlateNumber(userVehicle.getVehicle().getPlate());
                parkingCard.setParkingVehicleType(tspUtils.getMapVehicleType().get(userVehicle.getVehicle().getType()));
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
                // TODO: store parking card as list, saveAll them then send in batch to that queue
                ParkingCard saved = simpleParkingCardRepository.save(parkingCard);
                mapCard = new MapTspUserVehicleParkingCard();
                mapCard.setParkingCardId(parkingCardId);
                mapCard.setParkingStationId(parkingStationId);
                mapCard.setTspUserVehicleId(uvId);
                mongoTemplate.save(mapCard);
            } else {
                parkingCardId = mapCard.getParkingCardId();
                Update update = new Update();
                UpdateParkingCard.code(update, userVehicle.getUser().getNearcard());
                UpdateParkingCard.parkingStationId(update, parkingStationId);
                UpdateParkingCard.headquarterId(update, parkingStation.getHeadquarterId());

                UpdateParkingCard.customerPhoneNumber(update, userVehicle.getUser().getPhone());
                UpdateParkingCard.customerFullName(update, userVehicle.getUser().getFullname());
                UpdateParkingCard.customerEmail(update, userVehicle.getUser().getEmail());

                UpdateParkingCard.parkingVehiclePlateNumber(update, userVehicle.getVehicle().getPlate());
                UpdateParkingCard.parkingVehicleType(update, tspUtils.getMapVehicleType().get(userVehicle.getVehicle().getType()));
                UpdateParkingCard.parkingVehicleColor(update, userVehicle.getVehicle().getColor());
                UpdateParkingCard.parkingVehicleBrand(update, userVehicle.getVehicle().getBrand());

                if (userVehicle.getTicket() != null) {
                    UpdateParkingCard.startedAt(update, userVehicle.getTicket().getStart_date() * 1000);
                    UpdateParkingCard.expiredAt(update, userVehicle.getTicket().getEnd_date() * 1000);
                    UpdateParkingCard.activateStatus(update, userVehicle.getTicket().getIs_disable() ? ParkingCardActivateStatus.DE_ACTIVATED : ParkingCardActivateStatus.ACTIVATED);
                }

                if (Objects.equals(userVehicle.getIo_status(), "ENTRANCE")) {
                    UpdateParkingCard.usingStatus(update, ParkingCardUsingStatus.IN_PARKING_STATION);
                } else if (Objects.equals(userVehicle.getIo_status(), "EXIT")) {
                    UpdateParkingCard.usingStatus(update, ParkingCardUsingStatus.OUT_PARKING_STATION);
                }

                UpdateParkingCard.qrCode(update, userVehicle.getUser().getQr_code());
                mongoTemplate.updateFirst(Q.id(parkingCardId), update, ParkingCard.class);
            }
            rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, parkingCardId);
            log.info("mapToParkingCardV2 tsp {} card {}", userVehicle.getId(), parkingCardId);
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_END_USER_ACCOUNT_V2, autoDelete = "false"))
    public void mapToEndUserAccountV2(ManyMessage2<Object> message) {
        ObjectMapper objectMapper = new ObjectMapper();
        String parkingStationId = message.getParkingStationId();
        // FIXME: bui manh truong
        for (Object x : message.getData()) {
            try {
                TspUserVehicle userVehicle = objectMapper.convertValue(x, TspUserVehicle.class);
                if (userVehicle.getUser() == null) continue;
                String phoneNumber = userVehicle.getUser().getPhone();
                if (phoneNumber == null) continue;
                if (userVehicle.getVehicle() == null) userVehicle.setVehicle(new TspVehicle());
                if (userVehicle.getTicket() == null) userVehicle.setTicket(new TspTicket());
                EndUserAccount endUserAccount = simpleEndUserAccountRepository.findByPhoneNumber(phoneNumber)
                        .orElseThrow(() -> new NotFoundException(NS.create().endUsers().phoneNumbers(userVehicle.getUser().getPhone())));
                // add mapping between user vehicle and end user account via phone number
                mongoTemplate.upsert(
                        new Query(Criteria.where(UpdateMapTspUserVehicleEndUserAccount.endUserAccountId).is(endUserAccount.getId())
                                .and(UpdateMapTspUserVehicleEndUserAccount.tspUserVehicleId).is(userVehicle.getId())
                                .and(UpdateMapTspUserVehicleEndUserAccount.parkingStationId).is(parkingStationId)
                        ),
                        UpdateMapTspUserVehicleEndUserAccount.phoneNumber(phoneNumber),
                        MapTspUserVehicleEndUserAccount.class
                );
                log.info("mapToEndUserAccountV2 tsp {} user {}", userVehicle.getId(), endUserAccount.getId());
            } catch (NotFoundException e) {
                log.warn("mapToEndUserAccountV2 error not found {}", e.getId());
            } catch (Exception e) {
                log.error("", e);
            }
        }
    }
}
