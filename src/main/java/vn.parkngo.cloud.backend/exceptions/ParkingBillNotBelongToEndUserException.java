package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class ParkingBillNotBelongToEndUserException extends SafeException {
    @Getter
    private final String parkingBillId;
    @Getter
    private final String endUserAccountId;

    public ParkingBillNotBelongToEndUserException(String billId, String accountId) {
        super("PARKING_BILL_NOT_BELONG_TO_END_USER");
        this.parkingBillId = billId;
        this.endUserAccountId = accountId;
        this.errorCode = BaseResponseCode.PARKING_BILL_NOT_BELONG_TO_END_USER;
    }
}
