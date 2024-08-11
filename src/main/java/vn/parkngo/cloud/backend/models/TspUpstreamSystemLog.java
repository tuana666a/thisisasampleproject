package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class TspUpstreamSystemLog {
    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String parkingStationId;
    private String content;
    private ObjectId fileId;
    private Long timestamp;
    private Long createdAt;
    private String createdBy;

    public TspUpstreamSystemLog() {
        this.id = genId();
    }

    public static String genId() {
        return "log-" + new ObjectId();
    }

    public static String genId(Object id) {
        return "log-" + id;
    }
}
