package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "headquarterLinking")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class HeadquarterLinking {
    @Id
    private String id;
    private String id1;
    private String id2;
    private Boolean isDeleted = false;
    private Long createdAt;
    private String createdBy;

    public HeadquarterLinking() {
        this.id = genId();
    }

    public static String genId() {
        return "link-" + new ObjectId();
    }
}
