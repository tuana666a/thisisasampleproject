package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingBill")
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingBill {
    @Id
    private String id;
    private String billTimeId; // "year-month"
    private String parkingCardId;
    private String parkingCardCode;
    private String headquarterId;
    private String parkingStationId;
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private Double value;
    private Integer status;
    private String describe;
    private Long createdAt;

    public ParkingBill() {
        this.id = genId();
    }

    public static String genId() {
        return "bill-" + new ObjectId();
    }
}
