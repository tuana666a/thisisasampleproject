package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tspParkingHistory")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class TspParkingHistory {
    @Id
    private String id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parking_station_id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarter_id;
    private String uv_id;
    private String plate;

    private String lane_id;
    private String uid_camera_service_in;
    private String uid_camera_service_overview_in;
    private String warning_in;
    private String image_in_path;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId image_in_file_id;
    private String overview_image_in_path;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId overview_image_in_file_id;
    private String allowed_in_by;

    private Long allowed_in_at;
    private String uid_camera_service_out;
    private String uid_camera_service_overview_out;
    private String warning_out;
    private String image_out_path;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId image_out_file_id;
    private String overview_image_out_path;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId overview_image_out_file_id;
    private String allowed_out_by;
    private Long allowed_out_at;
    private Double money;
    private String method;
    private String detail;
    private String status;
    private String allowed_in_time;
    private String allowed_out_time;

    public TspParkingHistory(String id) {
        this(id, null);
    }

    public TspParkingHistory(String id, ObjectId parking_station_id) {
        this(id, parking_station_id, null);
    }

    public TspParkingHistory(String id, ObjectId parking_station_id, ObjectId headquarter_id) {
        this.id = id;
        this.parking_station_id = parking_station_id;
        this.headquarter_id = headquarter_id;
    }
}
