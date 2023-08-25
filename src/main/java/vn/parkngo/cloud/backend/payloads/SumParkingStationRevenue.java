package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

@Getter
@Setter
public class SumParkingStationRevenue {
    ObjectId parkingStationId;
    Double totalRevenue;
    Double totalDailyParkingCardRevenue;
    Double totalMonthlyParkingCardRevenue;
}
