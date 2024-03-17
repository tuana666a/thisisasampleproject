package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import nonapi.io.github.classgraph.json.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "actionLevel")
@Getter
@Setter
@GenerateUpdateTemplate
public class ActionLevel {
    @Id
    private String id;
    private String actionName;
    private int actionLevel;
}
