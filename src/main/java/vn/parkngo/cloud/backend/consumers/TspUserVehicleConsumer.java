package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardUsingStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.EndUserRegisterParkingStationMessage;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.backend.repositories.*;
import vn.parkngo.cloud.backend.utils.TspMapperUtils;

import java.util.LinkedList;
import java.util.List;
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
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleTspDownstreamOpLogUserVehicleRepository simpleTspDownstreamOpLogUserVehicleRepository;

    @Deprecated
    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD, autoDelete = "false"))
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

            rabbitTemplate.convertAndSend(QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, saved);
            log.info("mapToParkingCard tsp {} card {}", userVehicle.getId(), saved.getId());
        } catch (Exception e) {
            log.error("", e);
        }
    }

    @Deprecated
    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.MAP_TSP_USER_VEHICLE_TO_END_USER_ACCOUNT, autoDelete = "false"))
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

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_UPDATED_OP_LOG, autoDelete = "false"))
    public void createUpdatedOpLog(TspUserVehicle tspUserVehicle) {
        Op<Object> op = new Op<>();
        op.setType(Op.Type.UPDATE);
        op.setObject(tspUserVehicle);
        op.setTimestamp(System.currentTimeMillis());

        List<Op<Object>> ops = new LinkedList<>();
        ops.add(op);

        TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
        opLog.setOps(ops);
        opLog.setParkingStationId(tspUserVehicle.getParking_station_id());
        opLog.setCreatedAt(System.currentTimeMillis());

        TspDownstreamOpLogUserVehicle savedOpLog = simpleTspDownstreamOpLogUserVehicleRepository.save(opLog);

        log.info("onUpdate {} op-logs {}", tspUserVehicle.getId(), savedOpLog.getId());
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG, autoDelete = "false"))
    public void createCreatedOpLog(TspUserVehicle tspUserVehicle) {
        Op<Object> op = new Op<>();
        op.setType(Op.Type.INSERT);
        op.setObject(tspUserVehicle);
        op.setTimestamp(System.currentTimeMillis());

        List<Op<Object>> ops = new LinkedList<>();
        ops.add(op);

        TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
        opLog.setOps(ops);
        opLog.setParkingStationId(tspUserVehicle.getParking_station_id());
        opLog.setCreatedAt(System.currentTimeMillis());

        TspDownstreamOpLogUserVehicle savedOpLog = simpleTspDownstreamOpLogUserVehicleRepository.save(opLog);

        log.info("onCreate {} op-logs {}", tspUserVehicle.getId(), savedOpLog.getId());
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION))
    public void createCreatedOpLogWhenEndUserRegisterParkingStation(EndUserRegisterParkingStationMessage message) {
        EndUserAccount endUserAccount = mongoTemplate.findById(message.getEndUserAccountId(), EndUserAccount.class);
        ParkingStation parkingStation = mongoTemplate.findById(message.getParkingStationId(), ParkingStation.class);
        if (endUserAccount == null) {
            log.warn("onEndUserRegisterParkingStation endUserAccount is null");
            return;
        }

        if (parkingStation == null) {
            log.warn("onEndUserRegisterParkingStation parkingStation is null");
            return;
        }

        TspUser tspUser = new TspUser();
        tspUser.setPhone(endUserAccount.getPhoneNumber());
        tspUser.setEmail(endUserAccount.getEmail());
        tspUser.setFullname(endUserAccount.getFullName());

        TspUserVehicle tspUserVehicle = new TspUserVehicle();
        tspUserVehicle.setUser(tspUser);

        Op<Object> op = new Op<>();
        op.setType(Op.Type.INSERT);
        op.setObject(tspUserVehicle);
        op.setTimestamp(System.currentTimeMillis());

        List<Op<Object>> ops = new LinkedList<>();
        ops.add(op);

        TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
        opLog.setOps(ops);
        opLog.setParkingStationId(parkingStation.getId());
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setCreatedBy("QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION");

        TspDownstreamOpLogUserVehicle savedOpLog = simpleTspDownstreamOpLogUserVehicleRepository.save(opLog);

        log.info("tsp-user-vehicles {} op-logs {} (create) when end user register parking station", tspUserVehicle.getId(), savedOpLog.getId());
    }
}
