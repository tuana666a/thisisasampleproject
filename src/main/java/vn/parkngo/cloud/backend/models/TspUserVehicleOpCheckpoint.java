package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

@Document(collection = "tspUserVehicleOpCheckpoint")
@Getter
@Setter
public class TspUserVehicleOpCheckpoint {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parking_station_id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId software_account_id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId op_id;

    public TspUserVehicleOpCheckpoint() {
        this.op_id = new ObjectId("6328a0100000000000000000"); // default op_id 20-09-2022 @tuana9a birth day
    }
}
