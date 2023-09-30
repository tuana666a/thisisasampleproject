package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "parkingStationDeviceStatus")
@NoArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationDeviceStatus {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private Long currentNumTspDevices = 0L;
    private Long currentNumTspInactiveDevices = 0L;
    private Long currentNumTspActiveDevices = 0L;
    private Long currentNumCameras = 0L;
    private Long currentNumComputers = 0L;

    public ParkingStationDeviceStatus(ObjectId id) {
        this.id = id;
    }
}
