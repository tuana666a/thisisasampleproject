package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "parkingStationCurrentNumParkingCards")
@GenerateUpdateTemplate
public class ParkingStationCurrentNumParkingCards {
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private Long currentNumMonthlyParkingCards = 0L;
    private Long currentNumDailyParkingCards = 0L;

    private Long currentNumActivatedMonthlyParkingCards = 0L;
    private Long currentNumActivatedDailyParkingCards = 0L;
    private Long currentNumActivatedParkingCards = 0L;

    private Long currentNumInParkingStationParkingCards = 0L;
    private Long currentNumOutParkingStationParkingCards = 0L;

    public ParkingStationCurrentNumParkingCards(ObjectId id) {
        this.id = id;
    }
}
