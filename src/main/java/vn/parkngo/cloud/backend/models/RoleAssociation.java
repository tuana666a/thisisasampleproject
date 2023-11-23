package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "roleAssociation")
public class RoleAssociation {
    public String genId() {
        return "assoc-" + new ObjectId();
    }

    public RoleAssociation() {
        this.id = genId();
    }

    @Id
    private String id;

    private String accountNameSpace;
    private String roleId;
    private Long createdAt;
    private String createdBy;
    private String headquarterId;
    private String parkingStationId;
}