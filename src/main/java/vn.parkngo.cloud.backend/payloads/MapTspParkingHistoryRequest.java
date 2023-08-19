package vn.parkngo.cloud.backend.payloads;

import vn.parkngo.cloud.backend.models.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MapTspParkingHistoryRequest {
    private TspParkingHistory tspParkingHistory;
    private ParkingHistory parkingHistory;
    private ParkingHistory parkingHistoryIn;
    private ParkingHistory parkingHistoryOut;
    private ParkingSession parkingSession;
    private ParkingStation parkingStation;
    private TspUserVehicle tspUserVehicle;
    private ParkingCard parkingCard;
}
