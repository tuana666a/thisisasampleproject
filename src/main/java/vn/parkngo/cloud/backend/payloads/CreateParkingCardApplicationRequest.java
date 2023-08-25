package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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
