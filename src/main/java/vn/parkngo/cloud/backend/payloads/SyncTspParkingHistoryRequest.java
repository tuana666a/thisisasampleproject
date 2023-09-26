package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SyncTspParkingHistoryRequest {
    private TspUserVehicle uv;
    private TspParkingHistory history;
}
