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

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "softwareAccount")
@GenerateUpdateTemplate
public class SoftwareAccount {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private String username;
    @JsonIgnore
    private String password;
    private String apiKey;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parkingStationId;

    private Boolean isDeleted = false;
    private Boolean isDisabled = false;

    private Long lastLoginAt;
    private Long createdAt;
    private Long updatedAt;
}
