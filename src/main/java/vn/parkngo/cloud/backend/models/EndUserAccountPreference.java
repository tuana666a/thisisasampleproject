package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

import java.util.LinkedList;
import java.util.List;

@Document("endUserAccountPreference")
@Getter
@Setter
public class EndUserAccountPreference {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId endUserAccountId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId defaultParkingCardId;
    private List<ParkingVehicle> parkingVehicles = new LinkedList<>();
    private @Deprecated Boolean isQuickLoginWithFingerprint = false;
    private Boolean enableQuickLoginWithFingerprint = false;
    private String language;
}
