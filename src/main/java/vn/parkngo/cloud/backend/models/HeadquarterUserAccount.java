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
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "headquarterUserAccount")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@GenerateUpdateTemplate
public class HeadquarterUserAccount {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;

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

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;

    private Boolean isDeleted = false;
    private Boolean isDisabled = false;

    private Long createdAt;
    private Long updatedAt;
}
