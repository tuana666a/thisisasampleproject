package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateVipQrRequest {
    private String guestName;
    private String guestFullName;
    private String guestCompanyName;
    private String guestCompanyAddress;
    private String guestEmail;
    private String guestPhoneNumber;
    private String guestAddress;
    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;
    private String parkingVehicleBrand;
    private String parkingVehicleColor;
    private Long startAt;
    private Long endAt;
    private Boolean isDoubleCheck = true;
}
