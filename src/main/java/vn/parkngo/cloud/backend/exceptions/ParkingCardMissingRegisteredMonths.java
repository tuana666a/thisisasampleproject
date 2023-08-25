package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class ParkingCardMissingRegisteredMonths extends SafeException {
    private final String parkingCardId;

    public ParkingCardMissingRegisteredMonths(String parkingCardId) {
        super("PARKING_CARD_MISSING_REGISTERED_MONTHS");
        this.parkingCardId = parkingCardId;
        this.errorCode = BaseResponseCode.PARKING_CARD_MISSING_REGISTERED_MONTHS;
    }
}
