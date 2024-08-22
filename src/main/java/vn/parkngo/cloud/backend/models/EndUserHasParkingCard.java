package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "endUserHasParkingCard")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class EndUserHasParkingCard {
    private String id;
    private String endUserAccountId;
    private String parkingCardId;
    private String describe;

    public EndUserHasParkingCard() {
        this.id = genId();
    }

    public static String genId() {
        return "has-" + new ObjectId();
    }
}
