package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class MinimumBalanceException extends SafeException {
    private final long minimum;

    public MinimumBalanceException(long i) {
        super("MINIMUM_BALANCE");
        this.minimum = i;
        this.errorCode = BaseResponseCode.MINIMUM_BALANCE;
    }
}
