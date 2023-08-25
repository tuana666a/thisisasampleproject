package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class ParkingBillPaidException extends SafeException {
    private final String billId;

    public ParkingBillPaidException(String billId) {
        super("PARKING_BILL_PAID");
        this.billId = billId;
        this.errorCode = BaseResponseCode.PARKING_BILL_PAID;
    }
}
