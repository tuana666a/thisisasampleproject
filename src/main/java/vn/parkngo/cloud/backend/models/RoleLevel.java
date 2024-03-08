package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import nonapi.io.github.classgraph.json.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "roleLevel")
@Getter
@Setter
@GenerateUpdateTemplate
public class RoleLevel {
    @Id
    private String id;
    private String roleName;
    private int roleLevel;
}
