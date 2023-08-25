package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;

@Getter
@Setter
@ToString
public class CountNumVehicle {
    ObjectId parkingStationId;
    Long totalCount;
    Long countPetrolCar;
    Long countPetrolMotorbike;
    Long countElectricCar;
    Long countElectricMotorbike;
    Long countElectricBike;
}
