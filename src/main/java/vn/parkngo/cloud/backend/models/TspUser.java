package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.LinkedHashMap;
import java.util.List;

@Getter
@Setter
@ToString
@Deprecated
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
