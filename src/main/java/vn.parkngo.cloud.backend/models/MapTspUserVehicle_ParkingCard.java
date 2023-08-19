package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
@NoArgsConstructor
@Getter
@Setter
@Deprecated
public class MapTspUserVehicle_ParkingCard {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    private String tspUserVehicleId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingCardId;
    private String parkingCardCode;
    private String phoneNumber;
    private String plateNumber;
    private String describe;
}
