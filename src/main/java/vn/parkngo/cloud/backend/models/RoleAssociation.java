package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "roleAssociation")
@GenerateUpdateTemplate
@GenerateFieldName
// TODO inLinePermissions
public class RoleAssociation {
    @Id
    private String id;
    private String accountNameSpace;
    private String resourceNameSpace;
    private String resourceType;
    private String roleName;
    private String allowPageCodes;
    private String allowActionNames;
    @Deprecated
    private String allowActionPattern;
    private String defaultPageCode;
    private Boolean isCustomized = false;

    public RoleAssociation() {
        this.id = genId();
        this.allowActionNames = "";
        this.allowPageCodes = "";
    }

    public String genId() {
        return "assoc-" + new ObjectId();
    }
}