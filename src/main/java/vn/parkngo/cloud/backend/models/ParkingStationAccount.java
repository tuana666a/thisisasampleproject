package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "parkingStationAccount")
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@GenerateUpdateTemplate
public class ParkingStationAccount {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;

    private String localAccountId;

    private String username;

    @JsonIgnore
    private String password;

    private String role;

    private Boolean isDisabled = false;
}
