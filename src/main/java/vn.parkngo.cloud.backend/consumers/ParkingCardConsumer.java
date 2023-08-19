package vn.parkngo.cloud.backend.consumers;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleOpLogRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleRepository;
import vn.parkngo.cloud.backend.utils.TspMapperUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ParkingCardConsumer {
    private @Autowired SimpleTspUserVehicleRepository simpleTspUserVehicleRepository;
    private @Autowired SimpleTspUserVehicleOpLogRepository simpleTspUserVehicleOpLogRepository;
    private @Autowired RabbitTemplate rabbitTemplate;

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.CREATE_USER_VEHICLE_UPDATED_OP_LOG_WHEN_UPDATE_PARKING_CARD, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_CARD), key = RoutingKey.UPDATED),
    })
    public void createTspUserVehicleUpdatedOpLog(ParkingCard parkingCard) {
        try {
            String uvId = parkingCard.getTspUserVehicleId();
            TspUserVehicle userVehicle = simpleTspUserVehicleRepository.findById(uvId).orElseThrow(() -> new NotFoundException(NS.create().tspUserVehicles(uvId)));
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

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_CREATE_PARKING_CARD, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_CARD), key = RoutingKey.CREATED),
    })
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
        log.warn("createTspUserVehicleCreatedOpLog {}", NS.create().parkingCards(parkingCard.getId()).maps().tspUserVehicles());
        rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG, userVehicle);
    }
}
