package vn.parkngo.cloud.backend.payloads;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ParkingStationParkingCardUsageReportResponse {
    private String id;
    private String reportTimeId;
    private Long reportTimeCode;
    private Integer year;
    private Integer month;
    private Integer dayOfMonth;
    private String parkingStationId;
    private Long totalDailyParkingCardsUsage;
    private Long totalMonthlyParkingCardsUsage;
    private Long createdAt;
}
