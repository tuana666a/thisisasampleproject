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

@Document
@NoArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
public class MapTspUserVehicle_EndUserAccount {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private String tspUserVehicleId;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId endUserAccountId;
    private String phoneNumber;
    private String describe;
}
