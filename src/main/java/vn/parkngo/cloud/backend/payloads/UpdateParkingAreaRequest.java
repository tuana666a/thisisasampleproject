package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateParkingAreaRequest {
    private String id;
    private String name;

    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;

    private Integer parkingVehicleType;
    private Integer status;
}
