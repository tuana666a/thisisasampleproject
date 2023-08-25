package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
public class UpdateParkingStationRequest2 {
    private String id;

    private String name;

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


    private Integer openTime = 0;

    private Integer closedTime = 0;
}
