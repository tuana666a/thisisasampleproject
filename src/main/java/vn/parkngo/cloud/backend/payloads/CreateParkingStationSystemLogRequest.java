package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateParkingStationSystemLogRequest {
    private String content;
    private Long timestamp;
}
