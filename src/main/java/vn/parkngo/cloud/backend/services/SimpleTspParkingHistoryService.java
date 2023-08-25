package vn.parkngo.cloud.backend.services;

import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.TspParkingHistory;

@Service
public class SimpleTspParkingHistoryService extends SimpleService<TspParkingHistory, String> {
    public SimpleTspParkingHistoryService() {
        super(NS.TSP_PARKING_HISTORY);
    }
}
