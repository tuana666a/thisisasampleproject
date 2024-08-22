package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingStationDailyNumVehicleReport")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingStationDailyNumVehicleReport {
    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String reportTimeId;
    private Long reportTimeCode;
    private Integer year;
    private Integer month;
    private Integer dayOfMonth;
    private String parkingStationId;
    private Long dailyNumVehicles = 0L;
    private Long dailyNumPetrolMotorbikes = 0L;
    private Long dailyNumElectricMotorbikes = 0L;
    private Long dailyNumPetrolCars = 0L;
    private Long dailyNumElectricCars = 0L;
    private Long createdAt;

    public ParkingStationDailyNumVehicleReport() {
        this.id = genId();
    }

    public static String genId() {
        return "report-" + new ObjectId();
    }
}
