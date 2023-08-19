package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class ParkingStationSoftwareAccountLoginRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String password;
}
