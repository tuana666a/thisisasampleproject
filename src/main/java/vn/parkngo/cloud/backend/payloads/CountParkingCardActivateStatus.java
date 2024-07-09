package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class CountParkingCardActivateStatus {
    String parkingStationId;
    Long countActivated;
    Long countWaitForActivate;
    Long countActivatedDailyParkingCard;
    Long countActivatedMonthlyParkingCard;
    Long countWaitForActivateDailyParkingCard;
    Long countWaitForActivateMonthlyParkingCard;
}
