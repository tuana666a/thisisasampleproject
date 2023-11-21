package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SumParkingStationRevenue {
    String parkingStationId;
    Double totalRevenue;
    Double totalDailyParkingCardRevenue;
    Double totalMonthlyParkingCardRevenue;
}
