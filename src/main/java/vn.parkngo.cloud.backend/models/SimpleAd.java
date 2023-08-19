package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.LinkedList;
import java.util.List;

@Document(collection = "simpleAd")
@Getter
@Setter
public class SimpleAd {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

    private String title;
    private String content;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId previewImageFileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId iconFileId;

    private String link;
    private List<String> links = new LinkedList<>();

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;

    private Long startAt;
    private Long endAt;

    private Long createdAt;
    private Long updatedAt;
    private Integer placement; // vi tri dat quang cao
    private String targetEndUser;

    private Boolean alreadyBroadcastToEndUser = false;
    private Boolean notifyEndUser = false;
    private Boolean alreadyNotifiedEndUser = false;
}
