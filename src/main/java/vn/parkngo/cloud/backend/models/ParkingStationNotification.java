package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingStationNotification")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingStationNotification {
    @Id
    private String id; // TODO: mongodb clustered index: faster write, range query, better for historical data.
    private String headquarterId;
    private String parkingStationId;
    private Object data;
    private String title;
    private String body;
    private String image; // image url
    private Long createdAt;
    private Long notifyAt;

    public ParkingStationNotification() {
        this.id = genId();
    }

    public static String genId() {
        return "noti-" + new ObjectId();
    }
}
