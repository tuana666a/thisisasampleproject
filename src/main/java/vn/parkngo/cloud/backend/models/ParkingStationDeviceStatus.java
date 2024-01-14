package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ParkingStationDeviceStatus {
    private String id; // has the same id as parking device
    private Long currentNumTspDevices = 0L;
    private Long currentNumTspInactiveDevices = 0L;
    private Long currentNumTspActiveDevices = 0L;
    private Long currentNumCameras = 0L;
    private Long currentNumComputers = 0L;
}
