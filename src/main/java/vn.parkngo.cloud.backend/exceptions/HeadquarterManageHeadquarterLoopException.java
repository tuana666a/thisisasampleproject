package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class HeadquarterManageHeadquarterLoopException extends SafeException {
    @Getter
    private final String headquarterId;

    public HeadquarterManageHeadquarterLoopException(String headquarterId) {
        super("HEADQUARTER_MANAGE_HEADQUARTER_LOOP");
        this.headquarterId = headquarterId;
        this.errorCode = BaseResponseCode.HEADQUARTER_MANAGE_HEADQUARTER_LOOP;
    }
}
