package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class MinimumBalanceException extends SafeException {
    @Getter
    private final long minimum;

    public MinimumBalanceException(long i) {
        super("MINIMUM_BALANCE");
        this.minimum = i;
        this.errorCode = BaseResponseCode.MINIMUM_BALANCE;
    }
}
