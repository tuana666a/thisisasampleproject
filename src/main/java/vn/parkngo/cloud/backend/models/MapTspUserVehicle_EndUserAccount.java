package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "mapTspUserVehicle_EndUserAccount")
@Getter
@Setter
@GenerateUpdateTemplate
public class MapTspUserVehicle_EndUserAccount {
    @Id
    private String id;
    private String tspUserVehicleId;
    private String endUserAccountId;
    private String phoneNumber;
    private String describe;

    public MapTspUserVehicle_EndUserAccount() {
        this.id = genId();
    }

    public static String genId() {
        return "map-" + new ObjectId();
    }
}
