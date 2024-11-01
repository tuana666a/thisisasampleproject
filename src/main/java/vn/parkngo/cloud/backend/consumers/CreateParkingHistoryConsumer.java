package vn.parkngo.cloud.backend.consumers;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.VIP_QR;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

@Component
@Slf4j
@Profile("consumer")
public class CreateParkingHistoryConsumer {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.createParkingHistoryWhenVipQrConfirmed, autoDelete = "false"))
    public void createParkingHistoryWhenVipQrConfirmed(VIP_QR vipQr) {
        try {
            String parkingStationId = vipQr.getParkingStationId();
            ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                    .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(vipQr.getParkingStationId())));
            ParkingHistory parkingHistory = new ParkingHistory();

            parkingHistory.setParkingStationName(parkingStation.getName());
            parkingHistory.setParkingStationAddress(parkingStation.getAddress());
            parkingHistory.setParkingStationMapUrl(parkingStation.getMapUrl());
            parkingHistory.setParkingStationLatitude(parkingStation.getLatitude());
            parkingHistory.setParkingStationLongitude(parkingStation.getLongitude());

            parkingHistory.setParkingStationId(parkingStation.getId());
            parkingHistory.setHeadquarterId(parkingStation.getHeadquarterId());
            parkingHistory.setCustomerFullName(vipQr.getGuestFullName());
            parkingHistory.setCustomerPhoneNumber(vipQr.getGuestPhoneNumber());
            parkingHistory.setCustomerAddress(vipQr.getGuestAddress());

            parkingHistory.setParkingVehiclePlateNumber(vipQr.getParkingVehiclePlateNumber());
            parkingHistory.setParkingVehicleType(vipQr.getParkingVehicleType());
            parkingHistory.setParkingVehicleBrand(vipQr.getParkingVehicleBrand());
            parkingHistory.setParkingVehicleColor(vipQr.getParkingVehicleColor());

            parkingHistory.setCreatedAt(System.currentTimeMillis());
            ParkingHistory savedParkingHistory = mongoTemplate.save(parkingHistory);
            log.info("createParkingHistoryWhenVipQrConfirmed vip-qr {} parking-history {}", vipQr.getId(), savedParkingHistory.getId());
        } catch (SafeException e) {
            log.warn("createParkingHistoryWhenVipQrConfirmed vip-qr {} error {}", vipQr.getId(), e.toResponse());
        }
    }
}
