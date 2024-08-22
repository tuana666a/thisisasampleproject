package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "mapTspParkingHistoryParkingSession")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class MapTspParkingHistoryParkingSession {
    @Id
    private String id;
    private String parkingStationId;
    private String tspParkingHistoryId;
    private String parkingSessionId;
    private String describe;

    public MapTspParkingHistoryParkingSession() {
        this.id = genId();
    }

    public static String genId() {
        return "map-" + new ObjectId();
    }
}
