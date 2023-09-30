package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingBookingHistory")
@NoArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingBookingHistory {
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId endUserAccountId;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;

    private Double lat;
    private Double lng;
    private Double x;
    private Double y;
    private Double z;
    private Integer level; // đỗ tầng mấy

    private String parkingCardCode;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingCardId;

    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private String customerPhoneNumber;
    private String customerEmail;

    private Long startTime;
    private Long endTime;

    private Boolean isCanceled = false;
}
