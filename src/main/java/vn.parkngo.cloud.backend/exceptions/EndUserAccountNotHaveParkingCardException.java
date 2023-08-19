package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class EndUserAccountNotHaveParkingCardException extends SafeException {
    @Getter
    private final String endUserAccountId;
    @Getter
    private final String parkingCardId;

    public EndUserAccountNotHaveParkingCardException(String accountId, String parkingCardId) {
        super("END_USER_ACCOUNT_NOT_HAVE_PARKING_CARD");
        this.endUserAccountId = accountId;
        this.parkingCardId = parkingCardId;
        this.errorCode = BaseResponseCode.END_USER_ACCOUNT_NOT_HAVE_PARKING_CARD;
    }
}
