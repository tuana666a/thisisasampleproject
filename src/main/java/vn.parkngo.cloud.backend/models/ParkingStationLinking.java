package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "parkingStationLinking")
@NoArgsConstructor
@Getter
@Setter
public class ParkingStationLinking {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id1;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id2;

    private String createdBy;

    private Long createdAt;
}
