package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMapTspUserVehicleParkingCardRequest {
    private String parkingStationId;
    private String tspUserVehicleId;
    private String parkingCardId;
}
