package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;

@Getter
@Setter
public class TspSystemLog {
    // TODO: mongodb clustered index: faster write, range query, better for
    // historical data.
    @Id
    private String id;
    private String parkingStationId;
    private String content;
    private ObjectId fileId;
    private Long timestamp;
    private Long createdAt;
    private String createdBy;

    public TspSystemLog() {
        this.id = genId();
    }

    public static String genId() {
        return "log-" + new ObjectId();
    }

    public static String genId(Object id) {
        return "log-" + id;
    }
}
