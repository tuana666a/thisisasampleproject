package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "parkingBill")
@Getter
@Setter
public class ParkingBill {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    private String billTimeId; // "year-month"

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingCardId;
    private String parkingCardCode;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;

    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;

    private Double value;
    private Integer status;
    private String describe;

    private Long createdAt;
}
