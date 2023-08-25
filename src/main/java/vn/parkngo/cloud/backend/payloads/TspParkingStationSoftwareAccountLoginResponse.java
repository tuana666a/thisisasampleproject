package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TspParkingStationSoftwareAccountLoginResponse {
    private String id;
    private String username;
    private String token;
    private String parking_station_id;
}
