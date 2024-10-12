package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateParkingStationMaxNumVehiclesRequest {
    @Min(0)
    @Max(1000000)
    private Long maxNumVehicles;

    @Min(0)
    @Max(1000000)
    private Long maxNumPetrolMotorbikes;

    @Min(0)
    @Max(1000000)
    private Long maxNumPetrolCars;

    @Min(0)
    @Max(1000000)
    private Long maxNumElectricMotorbikes;

    @Min(0)
    @Max(1000000)
    private Long maxNumElectricCars;

    @Min(0)
    @Max(1000000)
    private Long maxNumBikes;
}
