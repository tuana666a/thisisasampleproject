package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspUserVehicle;

@Getter
@Setter
public class MapTspUserVehicleMessage {
    private String parkingStationId;
    private ParkingStation parkingStation;
    private TspUserVehicle tspUserVehicle;
}
