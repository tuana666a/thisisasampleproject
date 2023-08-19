package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tspParkingArea")
@Getter
@Setter
@NoArgsConstructor
public class TspParkingArea {
    @Id
    private String id;
    @JsonSerialize(using = ObjectIdToStringSerializer.class)
    private ObjectId parking_station_id;
    private String alias;
    private Integer max_size;
    private Integer current_size;

    public TspParkingArea(String id) {
        this.id = id;
    }
}
