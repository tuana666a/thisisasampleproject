package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;

@Getter
@Setter
public class ManyMessage2<T> extends ManyMessage<T> {
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;
}
