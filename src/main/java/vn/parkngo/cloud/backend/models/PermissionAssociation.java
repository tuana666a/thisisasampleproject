package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "permissionAssociation")
public class PermissionAssociation {
    public String genId() {
        return "assoc-" + new ObjectId();
    }

    public PermissionAssociation() {
        this.id = genId();
    }

    @Id
    private String id;

    private String accountNameSpace;
    private String accountId;
    private String permissionId;
    private Long createdAt;
    private String createdBy;
    private String headquarterId;
    private String parkingStationId;
}
