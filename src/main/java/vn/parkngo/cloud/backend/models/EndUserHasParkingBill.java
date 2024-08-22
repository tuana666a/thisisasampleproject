package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Document(collection = "endUserHasParkingBill")
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class EndUserHasParkingBill {
    @Id
    private String id;
    private String endUserAccountId;
    private String parkingBillId;

    public EndUserHasParkingBill() {
        this.id = genId();
    }

    public static String genId() {
        return "has-" + new ObjectId();
    }
}
