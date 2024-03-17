package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

import java.util.LinkedList;
import java.util.List;

@Document(collection = "tspDownstreamOpLogUserVehicle")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class TspDownstreamOpLogUserVehicle {
    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String parkingStationId;
    private List<Op<Object>> ops = new LinkedList<>();
    private Boolean ack = false;
    private Long createdAt;
    private String createdBy;

    public TspDownstreamOpLogUserVehicle() {
        this.id = genId();
    }

    public static String genId() {
        return "oplog-" + new ObjectId();
    }

    public static String genId(Object id) {
        return "oplog-" + id;
    }
}
