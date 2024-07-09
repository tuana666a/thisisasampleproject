package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

import java.util.LinkedList;
import java.util.List;

@Document(collection = "simpleAd")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class SimpleAd {
    @Id
    private String id;
    private String title;
    private String content;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId previewImageFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId iconFileId;
    private String link;
    private List<String> links = new LinkedList<>();
    private String parkingStationId;
    private String headquarterId;
    private Long startAt;
    private Long endAt;
    private Long createdAt;
    private Long updatedAt;
    private Integer placement; // vi tri dat quang cao
    private String targetEndUser;
    private Boolean alreadyBroadcastToEndUser = false;
    private Boolean notifyEndUser = false;
    private Boolean alreadyNotifiedEndUser = false;

    public SimpleAd() {
        this.id = genId();
    }

    public static String genId() {
        return "ad-" + new ObjectId();
    }
}
