package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "parkingStation")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingStation {
    @Id
    private String id;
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
    private Long currentNumVehicles = 0L;
    private Long currentNumPetrolMotorbikes = 0L;
    private Long currentNumElectricMotorbikes = 0L;
    private Long currentNumPetrolCars = 0L;
    private Long currentNumElectricCars = 0L;
    private Long currentNumBikes = 0L;
    private Long maxNumMonthlyParkingCards = 0L;
    private Long maxNumDailyParkingCards = 0L;
    private Long currentNumMonthlyParkingCards = 0L;
    private Long currentNumDailyParkingCards = 0L;
    private Long currentNumActivatedMonthlyParkingCards = 0L;
    private Long currentNumActivatedDailyParkingCards = 0L;
    private Long currentNumActivatedParkingCards = 0L;
    private Long currentNumInParkingStationParkingCards = 0L;
    private Long currentNumOutParkingStationParkingCards = 0L;
    private String headquarterId;
    private String softwareAccountId;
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
    private String tspDownStreamOpLogUserVehicleCollectionName;
    private Double rating = 0.0;
    private Integer openTime = 0;
    private Integer closedTime = 0;
    private Long createdAt;
    private Long updatedAt;
    private Long currentNumTspDevices = 0L;
    private Long currentNumTspInactiveDevices = 0L;
    private Long currentNumTspActiveDevices = 0L;
    private Long currentNumCameras = 0L;
    private Long currentNumComputers = 0L;
    private String rns;

    public ParkingStation() {
        this.id = genId();
    }

    public String updateRns() {
        this.rns = NS.builder().parkingStations(id).build();
        return this.rns;
    }

    public String updateTspDownStreamOpLogUserVehicleCollectionName() {
        this.tspDownStreamOpLogUserVehicleCollectionName = "tspDownStreamOpLogUserVehicle_" + this.id.split("-")[1];
        return this.tspDownStreamOpLogUserVehicleCollectionName;
    }

    public static String genId() {
        return "station-" + new ObjectId();
    }
}
