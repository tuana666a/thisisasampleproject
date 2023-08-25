package vn.parkngo.cloud.backend.payloads;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ParkingStationSoftwareAccountResponse {
    private String id;

    private String username;

    private String headquarterId;

    private String parkingStationId;

    private Boolean isDeleted;

    private Boolean isDisabled;

    private Long createdAt;

    private Long updatedAt;
}
