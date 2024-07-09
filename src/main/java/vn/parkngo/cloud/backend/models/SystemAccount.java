package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Getter
@Setter
@AllArgsConstructor
@Document(collection = "systemAccount")
@GenerateUpdateTemplate
@GenerateFieldName
public class SystemAccount {
    @Id
    private String id;
    private String username;
    @JsonIgnore
    private String password;
    private Boolean isDeleted = false;
    private Boolean isDisabled = false;
    private Long createdAt;
    private Long updatedAt;

    public SystemAccount() {
        this.id = genId();
    }

    public static String genId() {
        return "acc-" + new ObjectId();
    }
}