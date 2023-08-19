package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTspParkingStationDeviceRequest {
    private String id = null;
    private String rtsp_url;
    private String ip;
    private String port;
    private String image_url;
    private String name;
    private String describe;
}
