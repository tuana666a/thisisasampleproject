package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "tspParkingStationDevice")
@Getter
@Setter
@AllArgsConstructor
// TODO: migrate to ParkingStationDevice
@GenerateUpdateTemplate
@GenerateFieldName
public class TspParkingStationDevice {
    @Id
    private String id;
    private String rtsp_url;
    private String parking_station_id;
    private String parking_area_id;
    private String parking_gate_id;
    private String tsp_parking_area_id;
    private String ip;
    private String port;
    private String image_url;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId image_file_id;
    private String status;
    private Long startup_at; // ngay hoat dong
    private String name;
    private String describe;

    public TspParkingStationDevice() {
        this.id = genId();
    }

    public TspParkingStationDevice(String id) {
        this.id = id;
    }

    public static String genId() {
        return "dev-" + new ObjectId();
    }
}
