package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.constants.EndUserLevel;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "endUserAccount")
@Getter
@Setter
@AllArgsConstructor
@GenerateUpdateTemplate
@GenerateFieldName
public class EndUserAccount {
    @Id
    private String id;
    private String username;
    private String googleId;
    private String facebookId;
    private String phoneNumber;
    private String email;
    @JsonIgnore
    private String password;
    private String name;
    private String fullName;
    private String address;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId avatarFileId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId citizenIdCardFileId1;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId citizenIdCardFileId2;
    @Deprecated // only use for simple demo only
    private Double balance = 0.0;
    private String headquarterId;
    private String parkingStationId;
    private Boolean isDeleted = false;
    private Boolean isDisabled = false;
    private Integer level = EndUserLevel.LEVEL0;
    private Long createdAt;
    private Long updatedAt;
    private String rns;

    public EndUserAccount() {
        this.id = genId();
    }

    public String updateRns() {
        this.rns = NS.builder().endUsers(this.id).build();
        return this.rns;
    }

    public static String genId() {
        return "acc-" + new ObjectId();
    }
}
