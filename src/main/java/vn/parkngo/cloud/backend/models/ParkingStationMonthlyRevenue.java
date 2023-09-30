package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingStationMonthlyRevenue")
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationMonthlyRevenue {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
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
}
