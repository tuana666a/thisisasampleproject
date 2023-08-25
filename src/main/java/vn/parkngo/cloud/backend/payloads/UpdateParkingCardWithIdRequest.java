package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class UpdateParkingCardWithIdRequest {
    @NotBlank
    private String id;

    @NotBlank
    private String parkingCardCode;

    @NotNull
    private Integer parkingCardType;

    @NotBlank
    private String parkingVehiclePlateNumber;

    @NotNull
    private Integer parkingVehicleType;

    private @NotBlank String customerPhoneNumber;
    private @NotBlank String customerName;
    private String customerFullName;
    private String customerAddress;
    private String customerEmail;
    private String customerUsername;

    private String description;
}
