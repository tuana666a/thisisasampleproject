package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
public class CreateParkingStationRequest2 {
    @NotBlank
    private String name;
    @NotBlank
    private String address;
    @URL
    private String mapUrl;
    @URL
    private String parkingStationImageUrl;

    private Long maxNumVehicles;
    private Long maxNumElectricCars;
    private Long maxNumElectricMotorbikes;
    private Long maxNumBikes;

    @NotNull
    @Min(0)
    private Long maxNumPetrolMotorbikes = 0L;

    @NotNull
    @Min(0)
    private Long maxNumPetrolCars = 0L;

    @NotNull
    @Min(0)
    private Long maxNumMonthlyParkingCards = 0L;

    @NotNull
    @Min(0)
    private Long maxNumDailyParkingCards = 0L;

    private Double latitude;
    private Double longitude;

    private Boolean supportElectricBikeCharge = false;
    private Boolean supportElectricMotorbikeCharge = false;
    private Boolean supportElectricCarCharge = false;

    private Integer openTime = 0;
    private Integer closedTime = 0;
}
