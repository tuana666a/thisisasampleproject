package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingStation")
@NoArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingStation {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private String code;

    private String name;
    private String address;
    private String mapUrl;
    private @Deprecated String avatarUrl;
    private @Deprecated String parkingStationImageUrl;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId avatarFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId imageFileId; // don't remember what is this
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId photo1FileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId photo2FileId;

    private Double latitude;
    private Double longitude;
    @JsonIgnore
    private GeoJsonPoint geoLocation;

    private Long maxNumVehicles = 0L;
    private Long maxNumPetrolMotorbikes = 0L;
    private Long maxNumElectricMotorbikes = 0L;
    private Long maxNumPetrolCars = 0L;
    private Long maxNumElectricCars = 0L;
    private Long maxNumBikes = 0L;

    private @Deprecated Long currentNumVehicles = 0L;
    private @Deprecated Long currentNumPetrolMotorbikes = 0L;
    private @Deprecated Long currentNumElectricMotorbikes = 0L;
    private @Deprecated Long currentNumPetrolCars = 0L;
    private @Deprecated Long currentNumElectricCars = 0L;
    private @Deprecated Long currentNumBikes = 0L;

    private Long maxNumMonthlyParkingCards = 0L;
    private Long maxNumDailyParkingCards = 0L;

    private @Deprecated Long currentNumMonthlyParkingCards = 0L;
    private @Deprecated Long currentNumDailyParkingCards = 0L;

    private @Deprecated Long currentNumActivatedMonthlyParkingCards = 0L;
    private @Deprecated Long currentNumActivatedDailyParkingCards = 0L;
    private @Deprecated Long currentNumActivatedParkingCards = 0L;

    private @Deprecated Long currentNumInParkingStationParkingCards = 0L;
    private @Deprecated Long currentNumOutParkingStationParkingCards = 0L;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId softwareAccountId;

    private String parkingFeeUnit;

    private Double dailyParkingFee = 0.0;
    private Double dailyPetrolMotorbikeParkingFee = 0.0;
    private Double dailyElectricMotorbikeParkingFee = 0.0;
    private Double dailyPetrolCarParkingFee = 0.0;
    private Double dailyElectricCarParkingFee = 0.0;

    private Double monthlyParkingFee = 0.0;
    private Double monthlyPetrolMotorbikeParkingFee = 0.0;
    private Double monthlyElectricMotorbikeParkingFee = 0.0;
    private Double monthlyPetrolCarParkingFee = 0.0;
    private Double monthlyElectricCarParkingFee = 0.0;

    private Boolean supportElectricBikeCharge = false;
    private Boolean supportElectricMotorbikeCharge = false;
    private Boolean supportElectricCarCharge = false;
    private Boolean isTspBackSyncEnabled = false;

    private Double rating = 0.0;

    private Integer openTime = 0;
    private Integer closedTime = 0;

    private Long createdAt;
    private Long updatedAt;
}
