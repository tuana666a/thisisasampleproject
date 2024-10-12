package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDailyParkingFeeRequest {
    @DecimalMin("0.0")
    private Double dailyParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double dailyPetrolMotorbikeParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double dailyPetrolCarParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double dailyElectricMotorbikeParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double dailyElectricCarParkingFee = 0.0;
}
