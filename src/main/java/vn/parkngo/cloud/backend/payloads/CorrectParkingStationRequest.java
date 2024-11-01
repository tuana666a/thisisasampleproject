package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CorrectParkingStationRequest {
    private String parkingStationId;
    private String tspDownStreamOpLogUserVehicleCollectionName;
    private String tspSystemLogCollectionName;
    private String tspParkingHistoryCollectionName;
    private String tspAbnormalParkingHistoryCollectionName;
    private String tspUserVehicleCollectionName;
}
