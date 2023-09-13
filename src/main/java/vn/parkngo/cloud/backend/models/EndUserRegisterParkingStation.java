package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;

@Document(collection = "endUserRegisterParkingStation")
@Getter
@Setter
public class EndUserRegisterParkingStation {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId endUserAccountId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;
}
