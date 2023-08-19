package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.LinkedList;
import java.util.List;

@Document(collection = "tspUserVehicleOpLog")
@Getter
@Setter
public class TspUserVehicleOpLog {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parking_station_id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId next_id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId prev_id;
    private List<TspUserVehicleOp> ops = new LinkedList<>();
    private boolean ack = false;
    private Long created_at;
    private String created_by;
}
