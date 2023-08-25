package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
public class UpdateParkingStationCurrentNumVehiclesRequest {
    @Min(0)
    @Max(1000000)
    @NotNull
    private Long currentNumVehicles;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long currentNumPetrolMotorbikes;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long currentNumElectricMotorbikes;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long currentNumPetrolCars;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long currentNumElectricCars;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long currentNumBikes;
}