package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Getter
@Setter
@AllArgsConstructor
@Document(collection = "softwareAccount")
@GenerateUpdateTemplate
@GenerateFieldName
public class SoftwareAccount {
    @Id
    private String id;
    private String username;
    @JsonIgnore
    private String password;
    private String apiKey;
    private String headquarterId;
    private String parkingStationId;
    private Boolean isDeleted = false;
    private Boolean isDisabled = false;
    private Long lastLoginAt;
    private Long createdAt;
    private Long updatedAt;
    private String rns;

    public SoftwareAccount() {
        String id = genId();
        this.id = id;
        this.rns = NS.builder().softwareAccounts(id).build();
    }

    public static String genId() {
        return "acc-" + new ObjectId();
    }
}
