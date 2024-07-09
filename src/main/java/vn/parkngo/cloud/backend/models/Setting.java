package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "setting")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class Setting {
    @Id
    private String id;
    private String key;
    private String value;

    public Setting(String key, String value) {
        this.id = key;
        this.key = key;
        this.value = value;
    }
}
