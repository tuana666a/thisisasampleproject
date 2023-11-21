package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CountParkingCard {
    String parkingStationId;
    Long totalCount;
    Long countDailyParkingCard;
    Long countMonthlyParkingCard;
}
