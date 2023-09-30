package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

import java.util.LinkedList;
import java.util.List;

@Document("endUserAccountPreference")
@Getter
@Setter
@GenerateUpdateTemplate
public class EndUserAccountPreference {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId endUserAccountId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId defaultParkingCardId;
    private List<ParkingVehicle> parkingVehicles = new LinkedList<>();
    private Boolean enableQuickLoginWithFingerprint = false;
    private String language;
}
