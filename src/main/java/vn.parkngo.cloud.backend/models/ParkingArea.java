package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "parkingArea")
@Getter
@Setter
public class ParkingArea {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    private String area;
    private String code;
    private String alias;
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
