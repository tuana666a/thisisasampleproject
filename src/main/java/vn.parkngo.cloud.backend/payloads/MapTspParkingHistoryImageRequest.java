package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

@Getter
@Setter
public class MapTspParkingHistoryImageRequest {
    private String tspParkingHistoryId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId imageInFileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId imageOutFileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId overviewImageInFileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId overviewImageOutFileId;
}
