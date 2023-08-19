package vn.parkngo.cloud.backend.payloads;

import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateEndUserPreferenceDefaultParkingCardIdRequest {
    @NotNullObjectId
    private String defaultParkingCardId;
}
