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
public class UpdateParkingCardRequest {
    private @NotNull Integer type;

    private @NotBlank String parkingVehiclePlateNumber;
    private @NotNull Integer parkingVehicleType;
    private String parkingVehicleBrand;
    private String parkingVehicleColor;

    private @NotBlank String customerPhoneNumber;
    private @NotBlank String customerName;
    private String customerFullName;
    private String customerAddress;
    private String customerEmail;
    private String customerUsername;

    private String description;
}
