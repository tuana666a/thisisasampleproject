package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;

@Getter
@Setter
public class EndUserRegisterParkingStationMessage {
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId endUserAccountId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
}
