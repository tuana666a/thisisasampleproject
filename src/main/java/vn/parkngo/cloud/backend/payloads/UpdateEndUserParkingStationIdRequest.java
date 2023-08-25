package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

@Getter
@Setter
public class UpdateEndUserParkingStationIdRequest {
    @NotNull
    private String parkingStationId;
}
