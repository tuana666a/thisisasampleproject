package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "parkingCardAccessControl")
@NoArgsConstructor
@Getter
@Setter
public class ParkingCardAccessControl {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingCardId;
    private String parkingCardCode;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;
    private @Deprecated String headquarterCode;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    private @Deprecated String parkingStationCode;

    private Long createdAt;
    private String createdBy;

    private String describe;
}
