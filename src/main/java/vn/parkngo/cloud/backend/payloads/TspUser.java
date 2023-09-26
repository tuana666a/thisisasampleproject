package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.LinkedHashMap;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TspUser {
    private String fullname;
    private String nearcard;
    private String phone;
    private String email;
    private String face_id;
    private List<Object> face_ids;
    private String qr_code;
    private String department;
    private Object profile;
    private String avatar;
    private String type;
}
