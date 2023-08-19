package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "parkingSlot")
@Getter
@Setter
@NoArgsConstructor
public class ParkingSlot {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingAreaId;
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
}
