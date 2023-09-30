package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingArea")
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingArea {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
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

    private Long maxNumVehicles = 0L;
    private Long maxNumPetrolMotorbikes = 0L;
    private Long maxNumElectricMotorbikes = 0L;
    private Long maxNumPetrolCars = 0L;
    private Long maxNumElectricCars = 0L;
    private Long maxNumBikes = 0L;

    private Long createdAt;
    private String createdBy;
}
