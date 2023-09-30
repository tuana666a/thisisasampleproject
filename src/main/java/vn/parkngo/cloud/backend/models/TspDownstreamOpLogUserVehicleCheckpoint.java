package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "tspDownstreamOpLogUserVehicleCheckpoint")
@Getter
@Setter
@GenerateUpdateTemplate
public class TspDownstreamOpLogUserVehicleCheckpoint {
    public static ObjectId DEFAULT_OP_ID = new ObjectId("39472ed80000000000000000"); // default 14-06-2000 @tuana9a's crush birth day
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId softwareAccountId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId opId;

    public TspDownstreamOpLogUserVehicleCheckpoint() {
        this.opId = DEFAULT_OP_ID;
    }
}
