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
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.utils.JsonUtils;
import vn.parkngo.cloud.backend.utils.TspUtils;

import java.util.LinkedList;
import java.util.List;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class TspDownstreamOpLogUserVehicleConsumer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired TspUtils tspUtils;
    private @Autowired ParkingStationService parkingStationService;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated, autoDelete = "false"))
    public void createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated(ParkingCard parkingCard) {
        try {
            String parkingCardId = parkingCard.getId();
            String parkingStationId = parkingCard.getParkingStationId();
            var parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
            if (isNull(parkingStation))
                throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
            var tspUserVehicle = mongoTemplate.findOne(new Query(
                    Criteria.where(KTspUserVehicle.parkingCardId).is(parkingCardId)), TspUserVehicle.class,
                    parkingStationService.getThenCorrectTspUserVehicleCollectionName(parkingStation));
            if (isNull(tspUserVehicle)) {
                log.warn("createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated parkingStation {} card {} tspUserVehicle not found",
                        parkingStationId,
                        parkingCardId);
                return;
            }
            String uvId = tspUserVehicle.getId();
            var uv = JsonUtils.convert(tspUserVehicle.getRaw(), ParsedTspUserVehicle.class);
            if (uv.getUser() == null)
                uv.setUser(new ParsedTspUser());
            if (uv.getVehicle() == null)
                uv.setVehicle(new ParsedTspVehicle());
            if (uv.getTicket() == null)
                uv.setTicket(new ParsedTspTicket());
            // user
            if (parkingCard.getCode() != null) {
                uv.getUser().setNearcard(parkingCard.getCode());
            }
            if (parkingCard.getCustomerPhoneNumber() != null) {
                uv.getUser().setPhone(parkingCard.getCustomerPhoneNumber());
            }
            if (parkingCard.getCustomerFullName() != null) {
                uv.getUser().setFullname(parkingCard.getCustomerFullName());
            }
            if (parkingCard.getCustomerEmail() != null) {
                uv.getUser().setEmail(parkingCard.getCustomerEmail());
            }
            // plate
            if (parkingCard.getParkingVehiclePlateNumber() != null) {
                uv.getVehicle().setPlate(parkingCard.getParkingVehiclePlateNumber());
            }
            if (parkingCard.getParkingVehicleType() != null) {
                var type = parkingCard.getParkingVehicleType();
                uv.getVehicle().setType(tspUtils.getMapVehicleType().inverse().get(type));
            }
            if (parkingCard.getParkingVehicleColor() != null) {
                uv.getVehicle().setColor(parkingCard.getParkingVehicleColor());
            }
            if (parkingCard.getParkingVehicleBrand() != null) {
                uv.getVehicle().setBrand(parkingCard.getParkingVehicleBrand());
            }
            // ticket
            if (parkingCard.getStartedAt() != null) {
                uv.getTicket().setStart_date(parkingCard.getStartedAt());
            }
            if (parkingCard.getExpiredAt() != null) {
                uv.getTicket().setEnd_date(parkingCard.getExpiredAt());
            }
            if (parkingCard.getActivateStatus() != null) {
                var status = parkingCard.getActivateStatus();
                uv.getTicket().setIs_disable(tspUtils.getMapUserVehicleIsDisabled().inverse().get(status));
            }
            Op<Object> op = new Op<>();
            op.setType(Op.Type.UPDATE);
            op.setObject(uv);
            op.setTimestamp(System.currentTimeMillis());

            List<Op<Object>> ops = new LinkedList<>();
            ops.add(op);

            TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
            opLog.setOps(ops);
            opLog.setParkingStationId(parkingStationId);
            opLog.setCreatedAt(System.currentTimeMillis());

            mongoTemplate.save(opLog, parkingStationService.getThenCorrectTspDownStreamOpLogUserVehicleCollectionName(parkingStation));
            log.info("createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated card {} uv {} opLog {}",
                    parkingCardId, uvId,
                    opLog.getId());
        } catch (SafeException e) {
            log.info("createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated {}", e.toResponse());
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.createTspDownstreamOpLogUserVehicleWhenParkingCardCreated, autoDelete = "false"))
    public void createTspDownstreamOpLogUserVehicleWhenParkingCardCreated(ParkingCard parkingCard) {
        try {
            String parkingCardId = parkingCard.getId();
            String parkingStationId = parkingCard.getParkingStationId();
            ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
            if (isNull(parkingStation))
                throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
            String uvId = TspUtils.genTspUserVehicleId();
            ParsedTspUserVehicle uv = new ParsedTspUserVehicle();
            uv.setParkingCardId(parkingCardId);
            uv.setUser(new ParsedTspUser());
            uv.setVehicle(new ParsedTspVehicle());
            uv.setTicket(new ParsedTspTicket());
            // user
            if (parkingCard.getCode() != null) {
                uv.getUser().setNearcard(parkingCard.getCode());
            }
            if (parkingCard.getCustomerPhoneNumber() != null) {
                uv.getUser().setPhone(parkingCard.getCustomerPhoneNumber());
            }
            if (parkingCard.getCustomerFullName() != null) {
                uv.getUser().setFullname(parkingCard.getCustomerFullName());
            }
            if (parkingCard.getCustomerEmail() != null) {
                uv.getUser().setEmail(parkingCard.getCustomerEmail());
            }
            // plate
            if (parkingCard.getParkingVehiclePlateNumber() != null) {
                uv.getVehicle().setPlate(parkingCard.getParkingVehiclePlateNumber());
            }
            if (parkingCard.getParkingVehicleType() != null) {
                var type = parkingCard.getParkingVehicleType();
                uv.getVehicle().setType(tspUtils.getMapVehicleType().inverse().get(type));
            }
            if (parkingCard.getParkingVehicleColor() != null) {
                uv.getVehicle().setColor(parkingCard.getParkingVehicleColor());
            }
            if (parkingCard.getParkingVehicleBrand() != null) {
                uv.getVehicle().setBrand(parkingCard.getParkingVehicleBrand());
            }
            // ticket
            if (parkingCard.getStartedAt() != null) {
                uv.getTicket().setStart_date(parkingCard.getStartedAt());
            }
            if (parkingCard.getExpiredAt() != null) {
                uv.getTicket().setEnd_date(parkingCard.getExpiredAt());
            }
            if (parkingCard.getActivateStatus() != null) {
                var status = parkingCard.getActivateStatus();
                uv.getTicket().setIs_disable(tspUtils.getMapUserVehicleIsDisabled().inverse().get(status));
            }
            Op<Object> op = new Op<>();
            op.setType(Op.Type.INSERT);
            op.setObject(uv);
            op.setTimestamp(System.currentTimeMillis());

            List<Op<Object>> ops = new LinkedList<>();
            ops.add(op);

            TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
            opLog.setOps(ops);
            opLog.setParkingStationId(parkingStationId);
            opLog.setCreatedAt(System.currentTimeMillis());

            mongoTemplate.save(opLog, parkingStationService.getThenCorrectTspDownStreamOpLogUserVehicleCollectionName(parkingStation));
            log.info("createTspDownstreamOpLogUserVehicleWhenParkingCardCreated card {} uv {} opLog {}", parkingCardId,
                    uvId,
                    opLog.getId());
        } catch (SafeException e) {
            log.info("createTspDownstreamOpLogUserVehicleWhenParkingCardCreated {}", e.toResponse());
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.createTspDownstreamOpLogUserVehicleWhenEndUserRegisterParkingStation))
    public void createCreatedOpLogWhenEndUserRegisterParkingStation(EndUserRegisterParkingStationMessage message) {
        // TODO: FIXME: how can we prevent end user from register existing user vehicle:
        // base on phone number?
        var endUserAccount = message.getEndUserAccount();
        var parkingStation = mongoTemplate.findById(message.getParkingStationId(), ParkingStation.class);
        if (isNull(endUserAccount)) {
            log.warn("createCreatedOpLogWhenEndUserRegisterParkingStation endUserAccount is null");
            return;
        }
        if (isNull(parkingStation)) {
            log.warn("createCreatedOpLogWhenEndUserRegisterParkingStation parkingStation is null");
            return;
        }

        var user = new ParsedTspUser();
        user.setPhone(endUserAccount.getPhoneNumber());
        user.setEmail(endUserAccount.getEmail());
        user.setFullname(endUserAccount.getFullName());

        var uv = new ParsedTspUserVehicle();
        uv.setUser(user);

        Op<Object> op = new Op<>();
        op.setType(Op.Type.INSERT);
        op.setObject(uv);
        op.setTimestamp(System.currentTimeMillis());

        List<Op<Object>> ops = new LinkedList<>();
        ops.add(op);

        var opLog = new TspDownstreamOpLogUserVehicle();
        opLog.setOps(ops);
        opLog.setParkingStationId(parkingStation.getId());
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setCreatedBy("QueueName.createCreatedOpLogWhenEndUserRegisterParkingStation");

        TspDownstreamOpLogUserVehicle savedOpLog = mongoTemplate.save(opLog,
                parkingStationService.getThenCorrectTspDownStreamOpLogUserVehicleCollectionName(parkingStation));
        log.info("createCreatedOpLogWhenEndUserRegisterParkingStation parkingStation {} endUser {} opLogs {} uv {}",
                parkingStation.getId(),
                endUserAccount.getId(),
                savedOpLog.getId(),
                uv.getId());
    }
}
