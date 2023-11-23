package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "permission")
@Getter
@Setter
@GenerateUpdateTemplate
// TODO: this class in on implementation authorization so ignore it for now
public class Permission {
    public String genId() {
        return "pem-" + new ObjectId();
    }

    public Permission() {
        this.id = genId();
    }

    @Id
    private String id;
    private String accountId;
    private String accountType; // NameSpace.HEADQUARTER_ACCOUNT, NameSpace.SOFTWARE_ACCOUNT
    private String accountNameSpace; // headquarters/id/accounts/id
    private String action; // vn.parkngo.cloud.backend.constants.ActionCode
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
    private Integer type; // vn.parkngo.cloud.backend.constants.PermissionType
    private String headquarterId;
    private String parkingStationId;
}
