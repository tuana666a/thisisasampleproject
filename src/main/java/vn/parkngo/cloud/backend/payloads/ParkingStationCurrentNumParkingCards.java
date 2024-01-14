package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ParkingStationCurrentNumParkingCards {
    private String id; // has the same id as parking station
    private Long currentNumMonthlyParkingCards = 0L;
    private Long currentNumDailyParkingCards = 0L;
    private Long currentNumActivatedMonthlyParkingCards = 0L;
    private Long currentNumActivatedDailyParkingCards = 0L;
    private Long currentNumActivatedParkingCards = 0L;
    private Long currentNumInParkingStationParkingCards = 0L;
    private Long currentNumOutParkingStationParkingCards = 0L;
}
