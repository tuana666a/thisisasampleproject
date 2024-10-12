package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EndUserRegisterParkingStationRequest {
    @NotBlank
    private String parkingStationId;
}
