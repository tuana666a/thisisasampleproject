package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

@Document(collection = "parkingGate")
@Getter
@Setter
public class ParkingGate {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    private String area;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingAreaId;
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
}
