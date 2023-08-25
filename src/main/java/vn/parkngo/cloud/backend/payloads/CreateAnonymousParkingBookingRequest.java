package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAnonymousParkingBookingRequest {
    private String parkingCardCode;
    private String parkingCardId;

    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;

    private String customerName;
    private String customerFullName;
    private String customerPhoneNumber;
    private String customerEmail;

    private Long startTime;
    private Long endTime;
}
