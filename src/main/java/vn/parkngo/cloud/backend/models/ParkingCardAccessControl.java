package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingCardAccessControl")
@NoArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingCardAccessControl {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingCardId;
    private String parkingCardCode;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;
    private @Deprecated String headquarterCode;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;
    private @Deprecated String parkingStationCode;

    private Long createdAt;
    private String createdBy;

    private String describe;
}
