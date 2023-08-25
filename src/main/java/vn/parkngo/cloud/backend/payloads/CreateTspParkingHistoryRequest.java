package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateTspParkingHistoryRequest {
    private String id;
    private String uv_id;
    private String plate;

    private String lane_id;
    private String uid_camera_service_in;
    private String uid_camera_service_overview_in;
    private String warning_in;
    private String image_in_path;
    private String overview_image_in_path;
    private String allowed_in_by;

    private Long allowed_in_at;
    private String uid_camera_service_out;
    private String uid_camera_service_overview_out;
    private String warning_out;
    private String image_out_path;

    private String overview_image_out_path;
    private String allowed_out_by;
    private Long allowed_out_at;
    private Double money;
    private String method;
    private String detail;
    private String status;
    private String allowed_in_time;
    private String allowed_out_time;
}
