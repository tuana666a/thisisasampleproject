package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "parkingStationDeviceStatus")
@NoArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationDeviceStatus {
    @Id
    private String id; // has the same id as parking device
    private Long currentNumTspDevices = 0L;
    private Long currentNumTspInactiveDevices = 0L;
    private Long currentNumTspActiveDevices = 0L;
    private Long currentNumCameras = 0L;
    private Long currentNumComputers = 0L;

    public ParkingStationDeviceStatus(String id) {
        this.id = id;
    }
}
