package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
public class CreateParkingStationRequest1 {
    @NotBlank
    private String name;

    @NotBlank
    private String address;

    @URL
    private String mapUrl;

    @URL
    private String parkingStationImageUrl;

    @NotNull
    @Min(0)
    private Long maxNumPetrolMotorbikes;

    @NotNull
    @Min(0)
    private Long maxNumPetrolCars;

    @NotNull
    @Min(0)
    private Long maxNumMonthlyParkingCards;

    @NotNull
    @Min(0)
    private Long maxNumDailyParkingCards;

    private Boolean supportElectricBikeCharge;

    private Boolean supportElectricMotorbikeCharge;

    private Boolean supportElectricCarCharge;
}
