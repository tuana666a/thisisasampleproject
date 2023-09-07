package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingHistoryType;
import vn.parkngo.cloud.backend.constants.ParkingSessionStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingHistoryRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingSessionRepository;
import vn.parkngo.cloud.backend.utils.TspMapperUtils;

@Component
@Slf4j
@Profile("consumer")
public class MapTspParkingHistoryConsumer {
    @Autowired
    private SimpleParkingHistoryRepository simpleParkingHistoryRepository;

    @Autowired
    private SimpleParkingSessionRepository simpleParkingSessionRepository;

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY_IN, autoDelete = "false"))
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
            e.printStackTrace();
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(value = QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY_OUT, autoDelete = "false"))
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
}
