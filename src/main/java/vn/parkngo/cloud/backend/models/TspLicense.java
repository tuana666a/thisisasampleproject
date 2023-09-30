package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tspLicense")
@GenerateUpdateTemplate
public class TspLicense {
    @Id
    private String id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarter_id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parking_station_id;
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
}