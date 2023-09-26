package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Deprecated
public class TspUserVehicleOp {
    private Integer type;
    private Long timestamp;
    private TspUserVehicle object;
}
