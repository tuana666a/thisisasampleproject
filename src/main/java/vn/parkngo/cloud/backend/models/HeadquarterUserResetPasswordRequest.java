package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "headquarterUserResetPasswordRequest")
@GenerateFieldName
@GenerateUpdateTemplate
public class HeadquarterUserResetPasswordRequest {
    @Id
    private String id;
    private String phoneNumber;
    private String email; // TODO
    private String username; // TODO
    private String headquarterUserAccountId;
    private String otp;
    private Boolean isCompleted = false;
    private String newPassword;

    public HeadquarterUserResetPasswordRequest() {
        this.id = genId();
    }

    public static String genId() {
        return "req-" + new ObjectId();
    }
}
