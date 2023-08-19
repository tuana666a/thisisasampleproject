package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "headquarter")
@NoArgsConstructor
@Getter
@Setter
public class Headquarter {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

    @Deprecated
    private String headquarterCode;
    private String code;
    private Long level;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId photo1FileId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId photo2FileId;

    private String name;
    private String address;

    private Long totalStations = 0L;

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

    private Long createdAt;
    private String createdBy;
    private Long updatedAt;
}
