package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTspParkingAreaRequest {
    @Deprecated
    private String area;
    private String alias;
    private Integer max_size;
    private Integer current_size;
}
