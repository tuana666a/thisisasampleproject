package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateParkingCardUsageReportRequest {
    private Long totalDailyParkingCardsUsage;
    private Long totalMonthlyParkingCardsUsage;
}
