package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.models.EndUserAccount;

@Getter
@Setter
public class EndUserRegisterParkingStationMessage {
    private String endUserAccountId;
    private EndUserAccount endUserAccount;
    private String parkingStationId;
}
