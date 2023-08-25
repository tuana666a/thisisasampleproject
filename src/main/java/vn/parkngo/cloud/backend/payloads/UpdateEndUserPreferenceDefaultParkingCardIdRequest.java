package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

@Getter
@Setter
public class UpdateEndUserPreferenceDefaultParkingCardIdRequest {
    @NotNullObjectId
    private String defaultParkingCardId;
}
