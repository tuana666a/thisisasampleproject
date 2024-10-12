package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateParkingVehicleRequest {
    @NotNull
    private Integer type;

    @NotBlank
    private String plateNumber;
}
