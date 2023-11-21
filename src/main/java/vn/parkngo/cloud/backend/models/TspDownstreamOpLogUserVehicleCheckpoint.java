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
    public static ObjectId MINIMUM_OBJECT_ID = new ObjectId("39472ed80000000000000000"); // 14-06-2000

    public static String genId() {
        return "checkpoint-" + new ObjectId();
    }

    public TspDownstreamOpLogUserVehicleCheckpoint() {
        this.id = genId();
        this.opLogId = TspDownstreamOpLogUserVehicle.genId(MINIMUM_OBJECT_ID);
    }

    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String parkingStationId;
    private String softwareAccountId;
    @JsonSerialize(using = ToStringSerializer.class)
    private String opLogId;
}
