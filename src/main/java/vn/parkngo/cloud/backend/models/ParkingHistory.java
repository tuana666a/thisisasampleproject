package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingHistory")
@Getter
@Setter
@ToString
@GenerateUpdateTemplate
public class ParkingHistory {
    @Id
    private String id;
    private Integer type;
    private String parkingStationId;
    private String headquarterId;
    private String relatedParkingHistoryId;
    private String tspParkingHistoryId;
    private String tspParkingHistoryStatus;
    private String parkingSessionId;
    private String parkingStationName;
    private String parkingStationAddress;
    private String parkingStationMapUrl;
    private Double parkingStationLatitude;
    private Double parkingStationLongitude;
    private String parkingCardId;
    private Integer parkingCardType;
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
    private Long createdAt;

    public ParkingHistory() {
        this.id = genId();
    }

    public static String genId() {
        return "history-" + new ObjectId();
    }
}
