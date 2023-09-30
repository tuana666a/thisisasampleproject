package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

import java.util.LinkedHashMap;

@Document(collection = "endUserNotification")
@Getter
@Setter
@NoArgsConstructor
@GenerateUpdateTemplate
public class EndUserNotification {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId endUserAccountId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId sourceNotificationId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId sourceSimpleAdId;

    private LinkedHashMap data;
    private String title;
    private String body;
    private String image; // image url

    private Long createdAt;
    private Long notifyAt;
    private Boolean sent = false;
}
