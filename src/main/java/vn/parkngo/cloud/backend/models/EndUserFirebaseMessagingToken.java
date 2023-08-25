package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

@Document(collection = "endUserFirebaseMessagingToken")
@Getter
@Setter
@NoArgsConstructor
public class EndUserFirebaseMessagingToken {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId endUserAccountId;
    private String token;
}
