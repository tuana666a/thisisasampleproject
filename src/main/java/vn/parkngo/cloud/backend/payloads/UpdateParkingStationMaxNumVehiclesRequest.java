package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class UpdateParkingStationMaxNumVehiclesRequest {
    @Min(0)
    @Max(1000000)
    @NotNull
    private Long maxNumVehicles;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long maxNumPetrolMotorbikes;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long maxNumPetrolCars;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long maxNumElectricMotorbikes;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long maxNumElectricCars;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long maxNumBikes;
}
