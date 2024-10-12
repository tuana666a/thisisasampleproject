package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateParkingCardWithIdRequest {
    @NotBlank
    private String id;

    @NotBlank
    private String parkingCardCode;
    private Integer parkingCardType;

    @NotBlank
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;

    private @NotBlank String customerPhoneNumber;
    private @NotBlank String customerName;
    private String customerFullName;
    private String customerAddress;
    private String customerEmail;
    private String customerUsername;

    private String description;
}
