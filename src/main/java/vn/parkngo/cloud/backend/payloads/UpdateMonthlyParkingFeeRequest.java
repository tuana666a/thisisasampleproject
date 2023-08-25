package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.DecimalMin;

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
