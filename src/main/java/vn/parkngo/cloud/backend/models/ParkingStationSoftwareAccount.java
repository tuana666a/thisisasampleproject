package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "parkingStationSoftwareAccount")
public class ParkingStationSoftwareAccount {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    private String username;
    @JsonIgnore
    private String password;
    private String apiKey;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;

    private Boolean isDeleted = false;
    private Boolean isDisabled = false;

    private Long lastLoginAt;
    private Long createdAt;
    private Long updatedAt;
}
