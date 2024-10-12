package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingBookingHistory")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingBookingHistory {
    @Id
    private String id;
    private String endUserAccountId;
    private String parkingStationId;
    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
    private Integer level; // đỗ tầng mấy
    private String parkingCardCode;
    private String parkingCardId;
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private String customerPhoneNumber;
    private String customerEmail;
    private Long startTime;
    private Long endTime;
    private Boolean isCanceled = false;

    public ParkingBookingHistory() {
        this.id = genId();
    }

    public static String genId() {
        return "history-" + new ObjectId();
    }
}
