package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "parkingSession")
@Getter
@Setter
@NoArgsConstructor
public class ParkingSession {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingHistoryInId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingHistoryOutId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingHistoryId;
    private String tspParkingHistoryId;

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

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId imageInFileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId imageOutFileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId overviewImageInFileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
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
}
