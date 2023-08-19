package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class HeadquarterManageItselfException extends SafeException {
    @Getter
    private final String identity;

    public HeadquarterManageItselfException(String identity) {
        super("HEADQUARTER_MANAGE_ITSELF");
        this.identity = identity;
        this.errorCode = BaseResponseCode.HEADQUARTER_MANAGE_ITSELF;
    }
}
