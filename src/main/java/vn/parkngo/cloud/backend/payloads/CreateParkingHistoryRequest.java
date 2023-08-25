package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateParkingHistoryRequest {
    private Integer type;

    private String parkingCardId;
    private Integer parkingCardType;

    private String parkingVehiclePlateNumber;
    private Integer parkingVehicleType;

    private String customerPhoneNumber;
    private String customerFullName;
    private String customerName;
    private String customerAddress;
    private String customerEmail;
    private String customerUsername;

    private String method;
    private Double money;

    private Long createdAt;
}
