package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "headquarterManageHeadquarter")
@NoArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
public class HeadquarterManageHeadquarter {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId rootId;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId childId;

    private String createdBy;

    private Boolean isDeleted = false;

    private Long createdAt;
}