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

@Document(collection = "parkingStationDailyNumVehicleReport")
@Getter
@Setter
@NoArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationDailyNumVehicleReport {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private String reportTimeId;
    private Long reportTimeCode;
    private Integer year;
    private Integer month;
    private Integer dayOfMonth;

    private ObjectId parkingStationId;
    private Long dailyNumVehicles = 0L;
    private Long dailyNumPetrolMotorbikes = 0L;
    private Long dailyNumElectricMotorbikes = 0L;
    private Long dailyNumPetrolCars = 0L;
    private Long dailyNumElectricCars = 0L;
    private Long createdAt;
}
