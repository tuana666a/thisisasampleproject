package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "VIP_QR")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class VIP_QR {
    @Id
    private String id;
    private String headquarterId;
    private String parkingStationId;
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

    public VIP_QR() {
        this.id = genId();
    }

    public static String genId() {
        return "qr-" + new ObjectId();
    }
}
