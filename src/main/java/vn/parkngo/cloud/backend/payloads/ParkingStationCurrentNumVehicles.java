package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ParkingStationCurrentNumVehicles {
    private String id;
    private Long currentNumVehicles = 0L;
    private Long currentNumPetrolMotorbikes = 0L;
    private Long currentNumElectricMotorbikes = 0L;
    private Long currentNumPetrolCars = 0L;
    private Long currentNumElectricCars = 0L;
    private Long currentNumBikes = 0L;
}
