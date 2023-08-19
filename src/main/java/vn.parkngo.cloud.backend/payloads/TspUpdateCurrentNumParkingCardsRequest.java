package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;

@Getter
@Setter
public class TspUpdateCurrentNumParkingCardsRequest {
    private @Min(0) Long current_num_in_parking_station_parking_cards;
    private @Min(0) Long current_num_out_parking_station_parking_cards;
    private @Min(0) Long current_num_monthly_parking_cards;
    private @Min(0) Long current_num_daily_parking_cards;
    private @Min(0) Long current_num_activated_monthly_parking_cards;
    private @Min(0) Long current_num_activated_daily_parking_cards;
}
