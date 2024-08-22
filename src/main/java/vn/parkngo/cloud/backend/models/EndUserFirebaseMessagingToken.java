package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "endUserFirebaseMessagingToken")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class EndUserFirebaseMessagingToken {
    @Id
    private String id;
    private String endUserAccountId;
    private String token;

    public EndUserFirebaseMessagingToken() {
        this.id = genId();
    }

    public static String genId() {
        return "token-" + new ObjectId();
    }
}
