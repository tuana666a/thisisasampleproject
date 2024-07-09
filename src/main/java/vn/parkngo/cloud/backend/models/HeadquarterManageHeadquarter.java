package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code_generator.GenerateFieldName;
import vn.parkngo.cloud.code_generator.GenerateUpdateTemplate;

@Document(collection = "headquarterManageHeadquarter")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class HeadquarterManageHeadquarter {
    @Id
    private String id;
    private String rootId;
    private String childId;
    private String createdBy;
    private Boolean isDeleted = false;
    private Long createdAt;

    public HeadquarterManageHeadquarter() {
        this.id = genId();
    }

    public static String genId() {
        return "man-" + new ObjectId();
    }
}