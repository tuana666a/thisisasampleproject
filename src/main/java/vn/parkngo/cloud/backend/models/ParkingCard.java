package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingCard")
@Getter
@Setter
@ToString
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingCard {
    @Id
    private String id;
    private String code;
    private Integer type;
    private String qrCode;
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private String parkingVehicleBrand;
    private String parkingVehicleColor;
    private Long startedAt; // ngày bắt đầu có hiệu lực
    private Long registeredMonths; // số tháng đăng ký
    private Long expiredAt;
    private String customerPhoneNumber;
    private String customerFullName;
    private String customerName;
    private String customerAddress;
    private String customerEmail;
    private String customerUsername;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingVehicleRegistrationFileId1;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingVehicleRegistrationFileId2;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingVehicleImageFileId;
    private String description;
    private Double balance = 0.0;
    private String parkingStationId;
    private String headquarterId;
    private Boolean autoPayWithBalance = false;
    private Integer activateStatus;
    private Integer usingStatus;
    private Boolean isDeleted = false;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId lastImageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId lastImageOutFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId lastOverviewImageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId lastOverviewImageOutFileId;
    private Long lastUsedAt;
    private Long lastInAt;
    private Long lastOutAt;
    private Long createdAt;
    private Long updatedAt;
    private String createdBy;

    public ParkingCard() {
        this.id = genId();
    }

    public static String genId() {
        return "card-" + new ObjectId();
    }
}
