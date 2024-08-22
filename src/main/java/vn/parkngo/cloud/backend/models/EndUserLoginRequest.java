package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "endUserLoginRequest")
@Getter
@Setter
@GenerateFieldName
@GenerateUpdateTemplate
public class EndUserLoginRequest {
    @Id
    private String id;
    private String phoneNumber;
    private String email; // TODO
    private String username; // TODO
    private String endUserAccountId;
    private String otp;
    private Boolean isCompleted = false;

    public EndUserLoginRequest() {
        this.id = genId();
    }

    public static String genId() {
        return "req-" + new ObjectId();
    }
}
