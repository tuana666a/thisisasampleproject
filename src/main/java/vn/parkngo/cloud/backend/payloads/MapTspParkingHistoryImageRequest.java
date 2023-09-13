package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;

@Getter
@Setter
public class MapTspParkingHistoryImageRequest {
    private String tspParkingHistoryId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageOutFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageOutFileId;
}
