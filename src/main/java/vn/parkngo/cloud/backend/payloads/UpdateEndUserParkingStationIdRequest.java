package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateEndUserParkingStationIdRequest {
    @NotNull
    private String parkingStationId;
}
