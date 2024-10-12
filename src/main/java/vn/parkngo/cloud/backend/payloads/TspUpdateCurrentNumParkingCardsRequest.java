package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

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
