package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class CreateParkingVehicleRequest {
    @NotNull
    private Integer type;

    @NotBlank
    private String plateNumber;
}
