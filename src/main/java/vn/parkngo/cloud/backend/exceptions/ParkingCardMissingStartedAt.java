package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class ParkingCardMissingStartedAt extends SafeException {
    private final String parkingCardId;

    public ParkingCardMissingStartedAt(String parkingCardId) {
        super("PARKING_CARD_MISSING_STARTED_AT");
        this.parkingCardId = parkingCardId;
        this.errorCode = BaseResponseCode.PARKING_CARD_MISSING_STARTED_AT;
    }
}
