package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class ParkingBillNotBelongToEndUserException extends SafeException {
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
