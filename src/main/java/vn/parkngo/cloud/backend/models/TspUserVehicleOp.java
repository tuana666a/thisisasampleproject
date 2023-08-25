package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TspUserVehicleOp {
    private Integer type;
    private Long timestamp;
    private TspUserVehicle object;
}
