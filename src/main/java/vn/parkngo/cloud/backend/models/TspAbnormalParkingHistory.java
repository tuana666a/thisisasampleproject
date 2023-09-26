package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tspAbnormalParkingHistory")
@NoArgsConstructor
@Getter
@Setter
@ToString
@Deprecated
public class TspAbnormalParkingHistory {
    @Id
    private String id;
    private ObjectId parking_station_id;
    private ObjectId headquarter_id;
    private String action_type;
    private String value;
    private String lane_id;
    private String message;
    private String uid_camera_service;
    private String image_path;
    private ObjectId image_file_id;
    private String uid_camera_service_overview;
    private String overview_image_path;
    private ObjectId overview_image_file_id;
    private String actor = "auto";
    private Long time;
    private String history_id;
    private Boolean is_abnormal = false;

    public TspAbnormalParkingHistory(String id, ObjectId parkingStationId, ObjectId headquarterId) {
        this.id = id;
        this.parking_station_id = parkingStationId;
        this.headquarter_id = headquarterId;
    }
}
