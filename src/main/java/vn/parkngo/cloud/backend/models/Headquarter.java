package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "headquarter")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class Headquarter {
    @Id
    private String id;
    private String code;
    private Long level;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId photo1FileId;
    @JsonSerialize(using = ToStringSerializer.class)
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
    private String rns;

    public Headquarter() {
        this.id = genId();
    }

    public String updateRns() {
        this.rns = NS.builder().headquarters(this.id).build();
        return this.rns;
    }

    public static String genId() {
        return "hq-" + new ObjectId();
    }
}
