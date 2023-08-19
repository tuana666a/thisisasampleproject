package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;

public class LoginFailedException extends SafeException {
    public LoginFailedException() {
        super("LOGIN_FAILED");
        this.errorCode = BaseResponseCode.LOGIN_FAILED;
    }
}
