package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "headquarterUserAccount")
@Getter
@Setter
@AllArgsConstructor
@GenerateUpdateTemplate
@GenerateFieldName
public class HeadquarterUserAccount {
    @Id
    private String id;
    private String username;
    private String phoneNumber;
    private String email;
    @JsonIgnore
    private String password;
    private String name;
    private String fullName;
    private String address;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId avatarFileId;
    private String headquarterId;
    private String parkingStationId;
    private Boolean isDeleted = false;
    private Boolean isDisabled = false;
    private Long createdAt;
    private Long updatedAt;
    private String rns;

    public HeadquarterUserAccount() {
        this.id = genId();
    }

    public String updateRns() {
        this.rns = NS.builder().headquarterUsers(this.id).build();
        return this.rns;
    }

    public static String genId() {
        return "acc-" + new ObjectId();
    }
}
