package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "headquarterUserLoginRequest")
@Getter
@Setter
@GenerateFieldName
@GenerateUpdateTemplate
public class HeadquarterUserLoginRequest {
    @Id
    private String id;
    private String phoneNumber;
    private String email; // TODO
    private String username; // TODO
    private String headquarterUserAccountId;
    private String otp;
    private Boolean isCompleted = false;

    public HeadquarterUserLoginRequest() {
        this.id = genId();
    }

    public static String genId() {
        return "req-" + new ObjectId();
    }
}
