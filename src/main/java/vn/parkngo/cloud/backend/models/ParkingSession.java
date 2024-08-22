package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingSession")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingSession {
    @Id
    private String id;
    private String parkingStationId;
    private String headquarterId;
    private String parkingHistoryInId;
    private String parkingHistoryOutId;
    private String parkingHistoryId;
    private String parkingStationName;
    private String parkingStationAddress;
    private String parkingStationMapUrl;
    private Double parkingStationLatitude;
    private Double parkingStationLongitude;
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private String parkingVehicleBrand;
    private String parkingVehicleColor;
    private String customerPhoneNumber;
    private String customerFullName;
    private String customerName;
    private String customerAddress;
    private String customerEmail;
    private String customerUsername;
    private Double money;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageOutFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageInFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId overviewImageOutFileId;
    private String tspWarningInMessage;
    private String tspWarningOutMessage;
    private String tspUserDepartment;
    private String tspNearCard;
    private String tspFarCard;
    private Long inAt;
    private Long outAt;
    private Long createdAt;
    private Integer status;

    public ParkingSession() {
        this.id = genId();
    }

    public static String genId() {
        return "session-" + new ObjectId();
    }
}
