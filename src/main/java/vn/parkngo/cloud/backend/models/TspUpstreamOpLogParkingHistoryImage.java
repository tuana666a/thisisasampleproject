package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "tspUpstreamOpLogParkingHistoryImage")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class TspUpstreamOpLogParkingHistoryImage {
    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String tspParkingHistoryId;
    private String parkingStationId;
    private String headquarterId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageOutFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageOutFileId;

    public TspUpstreamOpLogParkingHistoryImage() {
        this.id = genId();
    }

    public static String genId() {
        return "oplog-" + new ObjectId();
    }
}
