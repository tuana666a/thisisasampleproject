package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "parkingCardAccessControl")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingCardAccessControl {
    @Id
    private String id;
    private String parkingCardId;
    private String parkingCardCode;
    private String headquarterId;
    private @Deprecated String headquarterCode;
    private String parkingStationId;
    private @Deprecated String parkingStationCode;
    private Long createdAt;
    private String createdBy;
    private String describe;

    public ParkingCardAccessControl() {
        this.id = genId();
    }

    public static String genId() {
        return "ac-" + new ObjectId();
    }
}
