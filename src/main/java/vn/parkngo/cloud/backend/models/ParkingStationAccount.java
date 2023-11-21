package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingStationAccount")
@Getter
@Setter
@AllArgsConstructor
@GenerateUpdateTemplate
// TODO: rename this class to TspParkingStationAccount? or use as a generic one?
public class ParkingStationAccount {
    @Id
    private String id;
    private String localAccountId;
    private String username;
    @JsonIgnore
    private String password;
    private String role;
    private Boolean isDisabled = false;

    public ParkingStationAccount() {
        this.id = genId();
    }

    public static String genId() {
        return "acc-" + new ObjectId();
    }
}
