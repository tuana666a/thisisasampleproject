package vn.parkngo.cloud.backend.services;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.TspParkingHistory;
import org.springframework.stereotype.Service;

@Service
public class SimpleTspParkingHistoryService extends SimpleService<TspParkingHistory, String> {
    public SimpleTspParkingHistoryService() {
        super(NS.TSP_PARKING_HISTORY);
    }
}
