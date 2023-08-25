package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;

@ToString
@Setter
@Getter
public class CountParkingCardActivateStatus {
    ObjectId parkingStationId;
    Long countActivated;
    Long countWaitForActivate;
    Long countActivatedDailyParkingCard;
    Long countActivatedMonthlyParkingCard;
    Long countWaitForActivateDailyParkingCard;
    Long countWaitForActivateMonthlyParkingCard;
}
