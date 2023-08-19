package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "headquarterUserPreference")
@Getter
@Setter
@NoArgsConstructor
public class HeadquarterUserPreference {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterUserAccountId;
    // preference
    private String defaultPageCode = "";
    private String language;
    // metadata
    private Long createdAt;
}
