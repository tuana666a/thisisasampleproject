package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "headquarterManageHeadquarter")
@NoArgsConstructor
@Getter
@Setter
public class HeadquarterManageHeadquarter {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId rootId;

    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId childId;

    private String createdBy;

    private Boolean isDeleted = false;

    private Long createdAt;
}