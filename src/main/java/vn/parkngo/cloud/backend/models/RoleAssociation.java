package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "roleAssociation")
@GenerateUpdateTemplate
@GenerateFieldName
public class RoleAssociation {
    @Id
    private String id;
    @Deprecated
    // use principal instead
    private String accountNameSpace;
    private String principal;
    @Deprecated
    // use resource instead
    private String resourceNameSpace;
    private String resource;
    private String resourceType;
    @Deprecated
    // use roleNames instead
    private String roleName;
    private String roleNames;
    @Deprecated
    private String allowPageCodes;
    @Deprecated
    private String allowActionNames;
    @Deprecated
    private String allowActionPattern;
    @Deprecated
    private String defaultPageCode;

    public RoleAssociation() {
        this.id = genId();
    }

    public String genId() {
        return "assoc-" + new ObjectId();
    }
}