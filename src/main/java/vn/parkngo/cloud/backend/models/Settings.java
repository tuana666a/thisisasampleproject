package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

import java.util.List;

@Document(collection = "settings")
@Getter
@Setter
@ToString(exclude = {"id"})
@GenerateUpdateTemplate
@GenerateFieldName
public class Settings {
    public String baseUrl;
    public String vipQrBaseUrl;
    public List<String> availableLanguages;
    @Id
    @JsonIgnore
    private ObjectId id;
}
