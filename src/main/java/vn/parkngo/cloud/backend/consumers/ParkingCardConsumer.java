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
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.TspDownstreamOpLogUserVehicle;
import vn.parkngo.cloud.backend.models.UpdateParkingCard;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspDownstreamOpLogUserVehicleRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.Q;
import vn.parkngo.cloud.backend.utils.TspUtils;

import java.util.LinkedList;
import java.util.List;

@Component
@Slf4j
@Profile("consumer")
public class ParkingCardConsumer {
    private @Autowired SimpleTspDownstreamOpLogUserVehicleRepository simpleTspDownstreamOpLogUserVehicleRepository;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired SimpleParkingCardRepository simpleParkingCardRepository;
    private @Autowired TspUtils tspUtils;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_USER_VEHICLE_UPDATED_OP_LOG_WHEN_UPDATE_PARKING_CARD, autoDelete = "false"))
    public void createTspUserVehicleUpdatedOpLog(String parkingCardId) {
        try {
            ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);
            ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                    .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));
            ObjectId parkingStationObjectId = parkingCard.getParkingStationId();
            String uvId = parkingCard.getTspUserVehicleId();
            TspUserVehicle uv = new TspUserVehicle();
            uv.setId(uvId);
            if (uv.getUser() == null) uv.setUser(new TspUser());
            if (uv.getVehicle() == null) uv.setVehicle(new TspVehicle());
            if (uv.getTicket() == null) uv.setTicket(new TspTicket());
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
                uv.getVehicle().setType(tspUtils.getMapVehicleType().inverse().get(parkingCard.getParkingVehicleType()));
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
                uv.getTicket().setIs_disable(tspUtils.getMapUserVehicleIsDisabled().inverse().get(parkingCard.getActivateStatus()));
            }
            Op<Object> op = new Op<>();
            op.setType(Op.Type.UPDATE);
            op.setObject(uv);
            op.setTimestamp(System.currentTimeMillis());

            List<Op<Object>> ops = new LinkedList<>();
            ops.add(op);

            TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
            opLog.setOps(ops);
            opLog.setParkingStationId(parkingStationObjectId);
            opLog.setCreatedAt(System.currentTimeMillis());

            TspDownstreamOpLogUserVehicle savedOpLog = simpleTspDownstreamOpLogUserVehicleRepository.save(opLog);
            log.info("createTspUserVehicleUpdatedOpLog card {} uv {} op-logs {}", parkingCardId, uvId, savedOpLog.getId());
        } catch (SafeException e) {
            log.info("createTspUserVehicleUpdatedOpLog {}", e.toResponse());
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_CREATE_PARKING_CARD, autoDelete = "false"))
    public void createTspUserVehicleCreatedOpLog(String parkingCardId) {
        try {
            ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);
            ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId).orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));
            ObjectId parkingStationObjectId = parkingCard.getParkingStationId();
            String uvId = TspUtils.genTspUserVehicleId();
            TspUserVehicle uv = new TspUserVehicle();
            uv.setUser(new TspUser());
            uv.setVehicle(new TspVehicle());
            uv.setTicket(new TspTicket());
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
                uv.getVehicle().setType(tspUtils.getMapVehicleType().inverse().get(parkingCard.getParkingVehicleType()));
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
                uv.getTicket().setIs_disable(tspUtils.getMapUserVehicleIsDisabled().inverse().get(parkingCard.getActivateStatus()));
            }
            Op<Object> op = new Op<>();
            op.setType(Op.Type.INSERT);
            op.setObject(uv);
            op.setTimestamp(System.currentTimeMillis());

            List<Op<Object>> ops = new LinkedList<>();
            ops.add(op);

            TspDownstreamOpLogUserVehicle opLog = new TspDownstreamOpLogUserVehicle();
            opLog.setOps(ops);
            opLog.setParkingStationId(parkingStationObjectId);
            opLog.setCreatedAt(System.currentTimeMillis());

            TspDownstreamOpLogUserVehicle savedOpLog = simpleTspDownstreamOpLogUserVehicleRepository.save(opLog);
            log.info("createTspUserVehicleCreatedOpLog card {} uv {} op-logs {}", parkingCardId, uvId, savedOpLog.getId());
            mongoTemplate.updateFirst(Q.id(parkingCardObjectId), UpdateParkingCard.tspUserVehicleId(uvId), ParkingCard.class);
        } catch (SafeException e) {
            log.info("createTspUserVehicleCreatedOpLog {}", e.toResponse());
        }
    }
}
