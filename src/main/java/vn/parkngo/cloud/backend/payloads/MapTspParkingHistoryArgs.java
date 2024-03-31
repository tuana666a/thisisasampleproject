package vn.parkngo.cloud.backend.payloads;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingSession;
import vn.parkngo.cloud.backend.models.ParkingStation;

@Builder
@Getter
@Setter
public class MapTspParkingHistoryArgs {
    private TspParkingHistory tspParkingHistory;
    private TspUserVehicle tspUserVehicle;
    private ParkingSession parkingSession;
    private ParkingStation parkingStation;
    private ParkingHistory parkingHistory;
}
