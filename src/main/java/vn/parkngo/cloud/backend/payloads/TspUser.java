package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.List;

@Getter
@Setter
public class TspUser {
    private String fullname;
    private String nearcard;
    private String phone;
    private String email;
    private String face_id;
    private List<Object> face_ids;
    private String qr_code;
    private String department;
    private LinkedHashMap profile;
    private String avatar;
    private String type;
}
