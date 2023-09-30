package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

import java.util.LinkedList;
import java.util.List;

@Document(collection = "tspUpstreamOpLogAbnormalParkingHistory")
@Getter
@Setter
@GenerateUpdateTemplate
public class TspUpstreamOpLogAbnormalParkingHistory {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    private List<Op<Object>> ops = new LinkedList<>();
    private Boolean ack = false;
    private Long createdAt;
    private String createdBy;
}
