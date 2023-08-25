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
public class TspUpdateParkingStationCurrentNumVehiclesRequest {
    @Min(0)
    @Max(1000000)
    @NotNull
    private Long current_num_vehicles;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long current_num_petrol_motorbikes;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long current_num_electric_motorbikes;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long current_num_petrol_cars;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long current_num_electric_cars;

    @Min(0)
    @Max(1000000)
    @NotNull
    private Long current_num_bikes;
}