package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class UpdateMaxNumParkingCardsRequest {
    @NotBlank
    @Min(0)
    @Max(1000000)
    private Long maxNumMonthlyParkingCards;

    @NotBlank
    @Min(0)
    @Max(1000000)
    private Long maxNumDailyParkingCards;
}
