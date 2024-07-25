package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "roleDefinition")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class RoleDefinition {
    @Id
    private String id; // roleName
    private String allowActionNames;
}
