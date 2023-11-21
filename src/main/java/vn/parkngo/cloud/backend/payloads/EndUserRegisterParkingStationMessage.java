package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EndUserRegisterParkingStationMessage {
    private String endUserAccountId;
    private String parkingStationId;
}
