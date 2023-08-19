package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateParkingGateRequest {
    private String id;
    private String code;
    private String parkingAreaId;
    private String name;
    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
}
