package vn.parkngo.cloud.backend.payloads;

import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class EndUserRegisterParkingStationRequest {
    @NotBlank
    @NotNullObjectId
    private String parkingStationId;
}
