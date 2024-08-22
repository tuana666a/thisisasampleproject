package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "notification")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class Notification {
    @Id
    private String id;
    private String headquarterId;
    private String parkingStationId;
    private String targetEndUser;
    private Object data; // json default object
    private String title;
    private String body;
    private String image; // image url
    private Long createdAt;
    private Long notifyAt;
    private Boolean sent = false;

    public Notification() {
        this.id = genId();
    }

    public static String genId() {
        return "noti-" + new ObjectId();
    }
}
