package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "endUserSimpleAd")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class EndUserSimpleAd {
    @Id
    private String id;
    private String endUserAccountId;
    private String simpleAdId;
    private Long updatedAt;

    public EndUserSimpleAd() {
        this.id = genId();
    }

    public static String genId() {
        return "ad-" + new ObjectId();
    }
}
