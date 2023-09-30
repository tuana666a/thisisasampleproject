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
@Document(collection = "parkingStationCurrentNumVehicles")
@NoArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationCurrentNumVehicles {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private Long currentNumVehicles = 0L;
    private Long currentNumPetrolMotorbikes = 0L;
    private Long currentNumElectricMotorbikes = 0L;
    private Long currentNumPetrolCars = 0L;
    private Long currentNumElectricCars = 0L;
    private Long currentNumBikes = 0L;

    public ParkingStationCurrentNumVehicles(ObjectId id) {
        this.id = id;
    }
}
