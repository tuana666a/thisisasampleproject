package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateParkingSlotRequest {
    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
    private String area;
    private Integer parkingVehicleType;
}
