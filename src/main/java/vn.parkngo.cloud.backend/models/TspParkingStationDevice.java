package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tspParkingStationDevice")
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class TspParkingStationDevice {
    @Id
    private String id;
    private String rtsp_url;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parking_station_id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parking_area_id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parking_gate_id;
    private String tsp_parking_area_id;
    private String ip;
    private String port;
    private String image_url;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId image_file_id;
    private String status;
    private Long startup_at; // ngay hoat dong
    private String name;
    private String describe;

    public TspParkingStationDevice(String id) {
        this.id = id;
    }
}
