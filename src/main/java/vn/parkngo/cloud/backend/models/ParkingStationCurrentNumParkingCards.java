package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Getter
@Setter
@Document(collection = "parkingStationCurrentNumParkingCards")
@GenerateUpdateTemplate
public class ParkingStationCurrentNumParkingCards {
    @Id
    private String id; // has the same id as parking station
    private Long currentNumMonthlyParkingCards = 0L;
    private Long currentNumDailyParkingCards = 0L;

    private Long currentNumActivatedMonthlyParkingCards = 0L;
    private Long currentNumActivatedDailyParkingCards = 0L;
    private Long currentNumActivatedParkingCards = 0L;

    private Long currentNumInParkingStationParkingCards = 0L;
    private Long currentNumOutParkingStationParkingCards = 0L;

    public ParkingStationCurrentNumParkingCards(String id) {
        this.id = id;
    }
}
