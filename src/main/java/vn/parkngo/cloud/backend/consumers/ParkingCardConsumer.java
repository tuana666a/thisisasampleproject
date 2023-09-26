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
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspDownstreamOpLogUserVehicleRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.TspMapperUtils;

@Component
@Slf4j
@Profile("consumer")
public class ParkingCardConsumer {
    private @Autowired SimpleTspUserVehicleRepository simpleTspUserVehicleRepository;
    private @Autowired SimpleTspDownstreamOpLogUserVehicleRepository simpleTspDownstreamOpLogUserVehicleRepository;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired SimpleParkingCardRepository simpleParkingCardRepository;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_USER_VEHICLE_UPDATED_OP_LOG_WHEN_UPDATE_PARKING_CARD, autoDelete = "false"))
    public void createTspUserVehicleUpdatedOpLog(String parkingCardId) {
        try {
            ObjectId parkingCardObjectId = ObjectIdUtils.force(parkingCardId);
            ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId)
                    .orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));
            String uvId = parkingCard.getTspUserVehicleId();
            TspUserVehicle userVehicle = simpleTspUserVehicleRepository.findById(uvId)
                    .orElseThrow(() -> new NotFoundException(NS.create().tspUserVehicles(uvId)));
            if (userVehicle.getUser() == null) userVehicle.setUser(new TspUser());
            if (userVehicle.getVehicle() == null) userVehicle.setVehicle(new TspVehicle());
            if (userVehicle.getTicket() == null) userVehicle.setTicket(new TspTicket());
            // user
            if (parkingCard.getCode() != null) {
                userVehicle.getUser().setNearcard(parkingCard.getCode());
            }
            if (parkingCard.getCustomerPhoneNumber() != null) {
                userVehicle.getUser().setPhone(parkingCard.getCustomerPhoneNumber());
            }
            if (parkingCard.getCustomerFullName() != null) {
                userVehicle.getUser().setFullname(parkingCard.getCustomerFullName());
            }
            if (parkingCard.getCustomerEmail() != null) {
                userVehicle.getUser().setEmail(parkingCard.getCustomerEmail());
            }
            // plate
            if (parkingCard.getParkingVehiclePlateNumber() != null) {
                userVehicle.getVehicle().setPlate(parkingCard.getParkingVehiclePlateNumber());
            }
            if (parkingCard.getParkingVehicleType() != null) {
                userVehicle.getVehicle().setType(TspMapperUtils.vehicleType.inverse().get(parkingCard.getParkingVehicleType()));
            }
            if (parkingCard.getParkingVehicleColor() != null) {
                userVehicle.getVehicle().setColor(parkingCard.getParkingVehicleColor());
            }
            if (parkingCard.getParkingVehicleBrand() != null) {
                userVehicle.getVehicle().setBrand(parkingCard.getParkingVehicleBrand());
            }
            // ticket
            if (parkingCard.getStartedAt() != null) {
                userVehicle.getTicket().setStart_date(parkingCard.getStartedAt());
            }
            if (parkingCard.getExpiredAt() != null) {
                userVehicle.getTicket().setEnd_date(parkingCard.getExpiredAt());
            }
            if (parkingCard.getActivateStatus() != null) {
                userVehicle.getTicket().setIs_disable(TspMapperUtils.uvIsDisabled.inverse().get(parkingCard.getActivateStatus()));
            }
            log.warn("createTspUserVehicleUpdatedOpLog {}", NS.create().parkingCards(parkingCard.getId()).maps().tspUserVehicles());
            rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_UPDATED_OP_LOG, userVehicle);
        } catch (SafeException e) {
            log.info("createTspUserVehicleUpdatedOpLog {}", e.toResponse());
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_CREATE_PARKING_CARD, autoDelete = "false"))
    public void createTspUserVehicleCreatedOpLog(ParkingCard parkingCard) {
        TspUserVehicle userVehicle = new TspUserVehicle();
        userVehicle.setUser(new TspUser());
        userVehicle.setVehicle(new TspVehicle());
        userVehicle.setTicket(new TspTicket());
        userVehicle.setParking_station_id(parkingCard.getParkingStationId());
        // user
        if (parkingCard.getCode() != null) {
            userVehicle.getUser().setNearcard(parkingCard.getCode());
        }
        if (parkingCard.getCustomerPhoneNumber() != null) {
            userVehicle.getUser().setPhone(parkingCard.getCustomerPhoneNumber());
        }
        if (parkingCard.getCustomerFullName() != null) {
            userVehicle.getUser().setFullname(parkingCard.getCustomerFullName());
        }
        if (parkingCard.getCustomerEmail() != null) {
            userVehicle.getUser().setEmail(parkingCard.getCustomerEmail());
        }
        // plate
        if (parkingCard.getParkingVehiclePlateNumber() != null) {
            userVehicle.getVehicle().setPlate(parkingCard.getParkingVehiclePlateNumber());
        }
        if (parkingCard.getParkingVehicleType() != null) {
            userVehicle.getVehicle().setType(TspMapperUtils.vehicleType.inverse().get(parkingCard.getParkingVehicleType()));
        }
        if (parkingCard.getParkingVehicleColor() != null) {
            userVehicle.getVehicle().setColor(parkingCard.getParkingVehicleColor());
        }
        if (parkingCard.getParkingVehicleBrand() != null) {
            userVehicle.getVehicle().setBrand(parkingCard.getParkingVehicleBrand());
        }
        // ticket
        if (parkingCard.getStartedAt() != null) {
            userVehicle.getTicket().setStart_date(parkingCard.getStartedAt());
        }
        if (parkingCard.getExpiredAt() != null) {
            userVehicle.getTicket().setEnd_date(parkingCard.getExpiredAt());
        }
        if (parkingCard.getActivateStatus() != null) {
            userVehicle.getTicket().setIs_disable(TspMapperUtils.uvIsDisabled.inverse().get(parkingCard.getActivateStatus()));
        }
        log.info("createTspUserVehicleCreatedOpLog {}", NS.create().parkingCards(parkingCard.getId()).maps().tspUserVehicles());
        rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG, userVehicle);
    }
}
