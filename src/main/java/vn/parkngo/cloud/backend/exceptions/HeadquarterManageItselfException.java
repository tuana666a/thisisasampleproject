package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class HeadquarterManageItselfException extends SafeException {
    private final String identity;

    public HeadquarterManageItselfException(String identity) {
        super("HEADQUARTER_MANAGE_ITSELF");
        this.identity = identity;
        this.errorCode = BaseResponseCode.HEADQUARTER_MANAGE_ITSELF;
    }
}
