package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class ParkingBillPaidException extends SafeException {
    @Getter
    private final String billId;

    public ParkingBillPaidException(String billId) {
        super("PARKING_BILL_PAID");
        this.billId = billId;
        this.errorCode = BaseResponseCode.PARKING_BILL_PAID;
    }
}
