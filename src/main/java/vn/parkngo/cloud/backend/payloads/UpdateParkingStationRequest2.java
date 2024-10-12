package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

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

    @Min(0)
    private Long maxNumPetrolMotorbikes;

    @Min(0)
    private Long maxNumPetrolCars;

    @Min(0)
    private Long maxNumMonthlyParkingCards;

    @Min(0)
    private Long maxNumDailyParkingCards;


    private Integer openTime = 0;

    private Integer closedTime = 0;
}
