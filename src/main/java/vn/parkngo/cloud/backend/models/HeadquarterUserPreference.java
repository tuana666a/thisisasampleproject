package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "headquarterUserPreference")
@Getter
@Setter
@GenerateUpdateTemplate
public class HeadquarterUserPreference {
    @Id
    private String id;
    private String headquarterUserAccountId;
    private String defaultPageCode;
    private String allowPageCodes;
    private String language;
    private Long createdAt;

    public HeadquarterUserPreference() {
        this.id = genId();
        this.allowPageCodes = "";
        this.defaultPageCode = "";
    }

    public static String genId() {
        return "pref-" + new ObjectId();
    }
}
