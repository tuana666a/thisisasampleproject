package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateParkingCardApplicationRequest {
    @NotNull
    private Integer parkingCardType;

    @NotBlank
    private String parkingVehiclePlateNumber;

    @NotNull
    private Integer parkingVehicleType;

    @NotNull
    private Long registeredMonths;

    @NotNull
    private Long startedAt;
}
