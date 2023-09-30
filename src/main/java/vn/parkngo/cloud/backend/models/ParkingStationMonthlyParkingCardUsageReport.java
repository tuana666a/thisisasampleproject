package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingStationMonthlyParkingCardUsageReport")
@Getter
@Setter
@NoArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationMonthlyParkingCardUsageReport {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private String reportTimeId;
    private Long reportTimeCode;
    private Integer year;
    private Integer month;
    private Integer dayOfMonth;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    private Long totalDailyParkingCardsUsage = 0L;
    private Long totalMonthlyParkingCardsUsage = 0L;
    private Long createdAt;
}
