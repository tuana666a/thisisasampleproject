package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

import java.util.LinkedHashMap;

@Document(collection = "notification")
@Getter
@Setter
@NoArgsConstructor
public class Notification {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    private String targetEndUser;

    private LinkedHashMap data; // json default object
    private String title;
    private String body;
    private String image; // image url

    private Long createdAt;
    private Long notifyAt;
    private Boolean sent = false;
}
