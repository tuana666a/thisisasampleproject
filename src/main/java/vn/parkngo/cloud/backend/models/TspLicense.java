package vn.parkngo.cloud.backend.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Getter
@Setter
@AllArgsConstructor
@Document(collection = "tspLicense")
@GenerateUpdateTemplate
@GenerateFieldName
public class TspLicense {
    @Id
    private String id;
    private String headquarter_id;
    private String parking_station_id;
    // payload
    private String company_name;
    private String type;
    private @Deprecated Long started_at;
    private Long startedAt;
    private Integer duration_months;
    private @Deprecated Long expired_at;
    private Long expiredAt;
    private String phone_number;
    private String customer;
    private String mac_address;
    private String computer_name;
    // other
    private String algorithm;
    private String secret;
    private String token;

    public TspLicense() {
        this.id = genId();
    }

    public static String genId() {
        return "license-" + new ObjectId();
    }
}