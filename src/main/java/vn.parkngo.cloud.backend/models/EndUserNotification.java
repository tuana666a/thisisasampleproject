package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.LinkedHashMap;

@Document(collection = "endUserNotification")
@Getter
@Setter
@NoArgsConstructor
public class EndUserNotification {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId endUserAccountId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId sourceNotificationId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId sourceSimpleAdId;

    private LinkedHashMap data;
    private String title;
    private String body;
    private String image; // image url

    private Long createdAt;
    private Long notifyAt;
    private Boolean sent = false;
}
