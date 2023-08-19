package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.constants.EndUserLevel;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "endUserAccount")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EndUserAccount {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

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

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId avatarFileId;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId citizenIdCardFileId1;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId citizenIdCardFileId2;

    @Deprecated // only use for simple demo only
    private Double balance = 0.0;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;

    private Boolean isDeleted = false;
    private Boolean isDisabled = false;

    private Integer level = EndUserLevel.LEVEL0;

    private Long createdAt;
    private Long updatedAt;
}
