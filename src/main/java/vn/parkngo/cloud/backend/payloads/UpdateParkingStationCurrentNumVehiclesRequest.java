package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateParkingStationCurrentNumVehiclesRequest {
    @Min(0)
    @Max(1000000)
    private Long currentNumVehicles;

    @Min(0)
    @Max(1000000)
    private Long currentNumPetrolMotorbikes;

    @Min(0)
    @Max(1000000)
    private Long currentNumElectricMotorbikes;

    @Min(0)
    @Max(1000000)
    private Long currentNumPetrolCars;

    @Min(0)
    @Max(1000000)
    private Long currentNumElectricCars;

    @Min(0)
    @Max(1000000)
    private Long currentNumBikes;
}