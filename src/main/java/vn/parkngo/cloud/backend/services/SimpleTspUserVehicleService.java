package vn.parkngo.cloud.backend.services;

import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.TspUserVehicle;

@Service
public class SimpleTspUserVehicleService extends SimpleService<TspUserVehicle, String> {
    public SimpleTspUserVehicleService() {
        super(NS.TSP_USER_VEHICLE);
    }
}
