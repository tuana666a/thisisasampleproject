package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

@Document(collection = "endUserTicket")
@Getter
@Setter
@NoArgsConstructor
public class EndUserTicket {
    @Id
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId endUserAccountId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId headquarterId;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parkingStationId;
    private String endUserPhoneNumber;
    private Integer type;
    private String title;

    private String content;
    private String image; // image url

    private Long createdAt;
    private Integer status;
}
