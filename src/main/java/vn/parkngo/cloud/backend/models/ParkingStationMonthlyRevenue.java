package vn.parkngo.cloud.backend.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingStationMonthlyRevenue")
@Getter
@Setter
@AllArgsConstructor
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingStationMonthlyRevenue {
    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String parkingStationId;
    private String reportTimeId;
    private Long reportTimeCode;
    private Integer year;
    private Integer month;
    private Integer dayOfMonth;
    private Double revenue = 0.0;
    private Double monthlyParkingCardRevenue = 0.0;
    private Double dailyParkingCardRevenue = 0.0;
    private String unit;
    private Long createdAt;

    public ParkingStationMonthlyRevenue() {
        this.id = genId();
    }

    public static String genId() {
        return "report-" + new ObjectId();
    }
}
