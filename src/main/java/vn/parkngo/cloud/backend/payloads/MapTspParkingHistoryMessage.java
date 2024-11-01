package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingSession;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParsedTspParkingHistory;
import vn.parkngo.cloud.backend.models.ParsedTspUserVehicle;
import vn.parkngo.cloud.backend.models.TspParkingHistory;

@Getter
@Setter
public class MapTspParkingHistoryMessage {
    private String parkingStationId;
    private ParkingStation parkingStation;
    private TspParkingHistory tspParkingHistory;
    private ParsedTspParkingHistory parsedTspParkingHistory;
    private ParsedTspUserVehicle parsedTspUserVehicle;
    private ParkingSession parkingSession;
    private ParkingHistory parkingHistoryIn;
    private ParkingHistory parkingHistoryOut;
}
