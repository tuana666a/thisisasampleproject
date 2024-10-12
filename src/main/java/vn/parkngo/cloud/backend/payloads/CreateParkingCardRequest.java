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
public class CreateParkingCardRequest {
    private @NotBlank String code;
    private @NotNull Integer type;

    private @NotBlank String parkingVehiclePlateNumber;
    private @NotNull Integer parkingVehicleType;
    private String parkingVehicleBrand;
    private String parkingVehicleColor;

    private String customerPhoneNumber;
    private String customerName;
    private String customerFullName;
    private String customerAddress;
    private String customerEmail;
    private String customerUsername;

    private String description;
}
