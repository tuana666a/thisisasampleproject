package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import nonapi.io.github.classgraph.json.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "roleLevel")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class RoleLevel {
    @Id
    private String id;
    private String roleName;
    private int roleLevel;
}
