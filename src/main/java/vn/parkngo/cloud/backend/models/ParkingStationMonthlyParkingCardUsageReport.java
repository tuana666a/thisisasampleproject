package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingStationMonthlyParkingCardUsageReport")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingStationMonthlyParkingCardUsageReport {
    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String reportTimeId;
    private Long reportTimeCode;
    private Integer year;
    private Integer month;
    private Integer dayOfMonth;
    private String parkingStationId;
    private Long totalDailyParkingCardsUsage = 0L;
    private Long totalMonthlyParkingCardsUsage = 0L;
    private Long createdAt;

    public ParkingStationMonthlyParkingCardUsageReport() {
        this.id = genId();
    }

    public static String genId() {
        return "report-" + new ObjectId();
    }
}
