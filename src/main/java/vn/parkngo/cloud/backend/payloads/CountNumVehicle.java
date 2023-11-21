package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CountNumVehicle {
    String parkingStationId;
    Long totalCount;
    Long countPetrolCar;
    Long countPetrolMotorbike;
    Long countElectricCar;
    Long countElectricMotorbike;
    Long countElectricBike;
}
