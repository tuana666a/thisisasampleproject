package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TspUpdateParkingStationMaxNumVehiclesRequest {
    @Min(0)
    @Max(1000000)
    private Long max_num_vehicles;

    @Min(0)
    @Max(1000000)
    private Long max_num_petrol_motorbikes;

    @Min(0)
    @Max(1000000)
    private Long max_num_petrol_cars;

    @Min(0)
    @Max(1000000)
    private Long max_num_electric_motorbikes;

    @Min(0)
    @Max(1000000)
    private Long max_num_electric_cars;

    @Min(0)
    @Max(1000000)
    private Long max_num_bikes;
}
