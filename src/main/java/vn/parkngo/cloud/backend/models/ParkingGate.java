package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingGate")
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingGate {
    @Id
    private String id;
    private String parkingStationId;
    private String area;
    private String parkingAreaId;
    private String code;
    private String alias;
    private String name;
    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
    private Integer status;
    private Long createdAt;
    private String createdBy;

    public ParkingGate() {
        this.id = genId();
    }

    public static String genId() {
        return "gate-" + new ObjectId();
    }
}
