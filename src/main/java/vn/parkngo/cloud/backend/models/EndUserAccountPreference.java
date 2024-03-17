package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

import java.util.LinkedList;
import java.util.List;

@Document("endUserAccountPreference")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class EndUserAccountPreference {
    @Id
    private String id;
    private String endUserAccountId;
    private String defaultParkingCardId;
    private List<ParkingVehicle> parkingVehicles = new LinkedList<>();
    private Boolean enableQuickLoginWithFingerprint = false;
    private String language;

    public EndUserAccountPreference() {
        this.id = genId();
    }

    public static String genId() {
        return "pref-" + new ObjectId();
    }
}
