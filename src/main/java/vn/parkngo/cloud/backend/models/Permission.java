package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "permission")
@NoArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
// TODO: this class in on implementation authorization so ignore it for now
public class Permission {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    // account
    private String accountId;
    private String accountType; // NameSpace.HEADQUARTER_ACCOUNT, NameSpace.SOFTWARE_ACCOUNT
    private String accountNameSpace; // headquarters/id/accounts/id
    // op code
    private String action; // c,r,u,d,*
    // resource
    private String resourceType; // NameSpace.WEBPAGE, NameSpace.PARKING_STATION
    private String resourceId; // parking station id, headquarter id, account id
    private String resourceNameSpace; // headquarters/*/parking-stations
    private String resource; // generic, can put everything, we currently use this for webpage codes
    // other metadata
    private String describe;
    private String updatedBy;
    private String createdBy;
    private Long updatedAt;
    private Long createdAt;
    private Integer type;
}
