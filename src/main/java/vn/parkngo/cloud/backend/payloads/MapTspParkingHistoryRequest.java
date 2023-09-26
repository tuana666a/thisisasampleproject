package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import vn.parkngo.cloud.backend.models.*;

@Getter
@Setter
@ToString
@Deprecated
public class MapTspParkingHistoryRequest {
    private vn.parkngo.cloud.backend.models.TspParkingHistory tspParkingHistory;
    private ParkingHistory parkingHistory;
    private ParkingHistory parkingHistoryIn;
    private ParkingHistory parkingHistoryOut;
    private ParkingSession parkingSession;
    private ParkingStation parkingStation;
    private vn.parkngo.cloud.backend.models.TspUserVehicle tspUserVehicle;
    private ParkingCard parkingCard;
}
