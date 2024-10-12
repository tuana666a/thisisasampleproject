package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParkingStationSoftwareAccountLoginRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String password;
}
