package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "parkingArea")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingArea {
    @Id
    private String id;
    private String parkingStationId;
    private String tspAreaId;
    private String code;
    private String tspAlias;
    private String name;
    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
    private Integer parkingVehicleType;
    private Integer status;
    private Long currentNumVehicles = 0L;
    private Long currentNumPetrolMotorbikes = 0L;
    private Long currentNumElectricMotorbikes = 0L;
    private Long currentNumPetrolCars = 0L;
    private Long currentNumElectricCars = 0L;
    private Long currentNumBikes = 0L;
    private Long maxNumVehicles = 0L;
    private Long maxNumPetrolMotorbikes = 0L;
    private Long maxNumElectricMotorbikes = 0L;
    private Long maxNumPetrolCars = 0L;
    private Long maxNumElectricCars = 0L;
    private Long maxNumBikes = 0L;
    private Long createdAt;
    private String createdBy;

    public ParkingArea() {
        this.id = genId();
    }

    public static String genId() {
        return "area-" + new ObjectId();
    }
}
