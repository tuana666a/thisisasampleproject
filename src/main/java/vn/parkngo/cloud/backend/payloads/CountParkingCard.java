package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;

@Getter
@Setter
@ToString
public class CountParkingCard {
    ObjectId parkingStationId;
    Long totalCount;
    Long countDailyParkingCard;
    Long countMonthlyParkingCard;
}
