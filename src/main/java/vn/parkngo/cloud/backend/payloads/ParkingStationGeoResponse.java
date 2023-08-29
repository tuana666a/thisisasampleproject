package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.models.ParkingStation;

@Getter
@Setter
public class ParkingStationGeoResponse extends ParkingStation {
    private Double distance;
    private String metric;
}
