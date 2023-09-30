package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingSlot")
@Getter
@Setter
@NoArgsConstructor
@GenerateUpdateTemplate
public class ParkingSlot {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ToStringSerializer.class)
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
