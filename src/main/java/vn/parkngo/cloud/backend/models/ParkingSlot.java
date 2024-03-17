package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "parkingSlot")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingSlot {
    @Id
    private String id;
    private String parkingStationId;
    private String parkingAreaId;
    private String area;
    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
    private Integer parkingVehicleType;
    private Integer status;
    private Long createdAt;
    private String createdBy;

    public ParkingSlot() {
        this.id = genId();
    }

    public static String genId() {
        return "slot-" + new ObjectId();
    }
}
