package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDailyNumVehicleReportRequest {
    private Long dailyNumVehicles;
    private Long dailyNumPetrolMotorbikes;
    private Long dailyNumElectricMotorbikes;
    private Long dailyNumPetrolCars;
    private Long dailyNumElectricCars;
}
