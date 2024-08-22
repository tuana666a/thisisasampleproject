package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingBooking")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingBooking {
    @Id
    private String id;
    private String endUserAccountId;
    private String parkingStationId;
    private String parkingSlotId;
    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
    private String area; // đỗ tầng mấy
    private Integer status;
    private String parkingCardCode;
    private String parkingCardId;
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private String customerName;
    private String customerFullName;
    private String customerPhoneNumber;
    private String customerEmail;
    private Long startTime;
    private Long endTime;
    private Boolean isCanceled = false;

    public ParkingBooking() {
        this.id = genId();
    }

    public static String genId() {
        return "book-" + new ObjectId();
    }
}
