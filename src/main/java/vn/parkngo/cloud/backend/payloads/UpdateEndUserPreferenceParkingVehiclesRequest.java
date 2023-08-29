package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.models.ParkingVehicle;

import java.util.List;

@Getter
@Setter
public class UpdateEndUserPreferenceParkingVehiclesRequest {
    private List<ParkingVehicle> parkingVehicles;
}
