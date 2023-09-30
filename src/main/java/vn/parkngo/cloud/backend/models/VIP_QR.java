package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "VIP_QR")
@Getter
@Setter
@GenerateUpdateTemplate
public class VIP_QR {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    private String code;
    private String content;
    private String guestName;
    private String guestFullName;
    private String guestEmail;
    private String guestCompanyName;
    private String guestCompanyAddress;
    private String guestPhoneNumber;
    private String guestAddress;
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private String parkingVehicleBrand;
    private String parkingVehicleColor;
    private Integer usingStatus;
    private Long usedAt;
    private Long startAt;
    private Long endAt;
    private Integer duration;
    private Long createdAt;
    private Boolean isDoubleCheck = false;
}
