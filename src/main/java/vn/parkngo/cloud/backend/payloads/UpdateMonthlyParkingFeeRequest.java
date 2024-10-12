package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMonthlyParkingFeeRequest {
    @DecimalMin("0.0")
    private Double monthlyParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double monthlyPetrolMotorbikeParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double monthlyPetrolCarParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double monthlyElectricMotorbikeParkingFee = 0.0;

    @DecimalMin("0.0")
    private Double monthlyElectricCarParkingFee = 0.0;
}
