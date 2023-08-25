package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

@Document(collection = "headquarterLinking")
@NoArgsConstructor
@Getter
@Setter
public class HeadquarterLinking {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id1;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id2;

    private Boolean isDeleted = false;

    private Long createdAt;

    private String createdBy;
}
