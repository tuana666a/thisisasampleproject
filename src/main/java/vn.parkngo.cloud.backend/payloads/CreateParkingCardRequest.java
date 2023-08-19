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
public class CreateParkingCardRequest {
    private @Deprecated String parkingCardCode;
    private @Deprecated Integer parkingCardType;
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
