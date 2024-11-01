package vn.parkngo.cloud.backend.models;

import java.util.LinkedHashMap;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class TspParkingHistory {
    @Id
    private String id;
    private String parkingStationId;
    private String parkingSessionId;
    private String parkingHistoryInId;
    private String parkingHistoryOutId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageOutFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageOutFileId;
    private LinkedHashMap<String, ?> raw;
    private String describe;
}
