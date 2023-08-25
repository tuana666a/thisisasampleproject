package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;

@Getter
@Setter
public class UpdateTspUserVehicleRequest {
    private String fullname;
    private String type;
    private String nearcard;
    private String phone;
    private String email;
    private String face_id;
    private String department;
    private LinkedHashMap profile;
    private String avatar;
}
