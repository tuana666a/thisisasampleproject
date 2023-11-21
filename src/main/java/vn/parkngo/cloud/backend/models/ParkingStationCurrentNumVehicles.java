package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "parkingStationCurrentNumVehicles")
@NoArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationCurrentNumVehicles {
    @Id
    private String id; // has the same id as parking station
    private Long currentNumVehicles = 0L;
    private Long currentNumPetrolMotorbikes = 0L;
    private Long currentNumElectricMotorbikes = 0L;
    private Long currentNumPetrolCars = 0L;
    private Long currentNumElectricCars = 0L;
    private Long currentNumBikes = 0L;

    public ParkingStationCurrentNumVehicles(String id) {
        this.id = id;
    }
}
