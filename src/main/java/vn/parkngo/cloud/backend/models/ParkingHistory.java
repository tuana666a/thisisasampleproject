package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingHistory")
@NoArgsConstructor
@Getter
@Setter
@ToString
@GenerateUpdateTemplate
public class ParkingHistory {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private Integer type;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId relatedParkingHistoryId;
    private String tspParkingHistoryId;
    private String tspParkingHistoryStatus;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingSessionId;

    private String parkingStationName;
    private String parkingStationAddress;
    private String parkingStationMapUrl;
    private Double parkingStationLatitude;
    private Double parkingStationLongitude;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingCardId;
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

    public ParkingHistory(ObjectId id) {
        this.id = id;
    }

    public ParkingHistory type(int type) {
        this.type = type;
        return this;
    }

    public ParkingHistory createdAt(long createdAt) {
        this.createdAt = createdAt;
        return this;
    }
}
