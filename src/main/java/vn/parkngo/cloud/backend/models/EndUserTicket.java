package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "endUserTicket")
@Getter
@Setter
@GenerateUpdateTemplate
public class EndUserTicket {
    @Id
    private String id;
    private String endUserAccountId;
    private String headquarterId;
    private String parkingStationId;
    private String endUserPhoneNumber;
    private Integer type;
    private String title;
    private String content;
    private String image; // image url
    private Long createdAt;
    private Integer status;

    public EndUserTicket() {
        this.id = genId();
    }

    public static String genId() {
        return "ticket-" + new ObjectId();
    }
}
