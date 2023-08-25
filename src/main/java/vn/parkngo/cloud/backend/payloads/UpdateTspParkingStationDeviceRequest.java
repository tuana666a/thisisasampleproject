package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTspParkingStationDeviceRequest {
    private String id;
    private String rtsp_url;
    private String parking_area_id;
    private String parking_gate_id;
    private String tsp_parking_area_id;
    private String ip;
    private String port;
    private String image_url;
    private String name;
    private String describe;
}
