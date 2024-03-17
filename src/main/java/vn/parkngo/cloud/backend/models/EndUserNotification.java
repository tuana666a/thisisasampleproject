package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "endUserNotification")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class EndUserNotification {
    @Id
    private String id;
    private String endUserAccountId;
    private String sourceNotificationId;
    private String sourceSimpleAdId;
    private Object data;
    private String title;
    private String body;
    private String image; // image url
    private Long createdAt;
    private Long notifyAt;
    private Boolean sent = false;

    public EndUserNotification() {
        this.id = genId();
    }

    public static String genId() {
        return "noti-" + new ObjectId();
    }
}
