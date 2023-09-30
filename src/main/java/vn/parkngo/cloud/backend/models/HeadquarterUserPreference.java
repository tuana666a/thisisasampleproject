package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "headquarterUserPreference")
@Getter
@Setter
@GenerateUpdateTemplate
public class HeadquarterUserPreference {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId headquarterUserAccountId;
    private String defaultPageCode;
    private String allowPageCodes;
    private String language;
    private Long createdAt;

    public HeadquarterUserPreference() {
        this.allowPageCodes = "";
        this.defaultPageCode = "";
    }
}
