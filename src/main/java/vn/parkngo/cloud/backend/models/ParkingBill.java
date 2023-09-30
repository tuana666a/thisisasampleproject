package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingBill")
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingBill {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private String billTimeId; // "year-month"

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingCardId;
    private String parkingCardCode;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;

    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;

    private Double value;
    private Integer status;
    private String describe;

    private Long createdAt;
}
