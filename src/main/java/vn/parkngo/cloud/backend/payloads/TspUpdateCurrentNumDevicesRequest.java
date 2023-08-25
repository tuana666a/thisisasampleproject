package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TspUpdateCurrentNumDevicesRequest {
    private Long current_num_tsp_devices = 0L;
    private Long current_num_tsp_inactive_devices = 0L;
    private Long current_num_tsp_active_devices = 0L;
    private Long current_num_cameras = 0L;
    private Long current_num_computers = 0L;
}
