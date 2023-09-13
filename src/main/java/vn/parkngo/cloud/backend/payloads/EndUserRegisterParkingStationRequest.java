package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class EndUserRegisterParkingStationRequest {
    @NotBlank
    private String parkingStationId;
}
