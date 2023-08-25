package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EndUserRegisterParkingStationMessage {
    private EndUserAccountMessage endUserAccountMessage;
    private ParkingStationMessage parkingStationMessage;
}
