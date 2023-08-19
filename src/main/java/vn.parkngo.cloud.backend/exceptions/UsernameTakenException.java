package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class UsernameTakenException extends SafeException {
    @Getter
    private final String username;

    public UsernameTakenException(String username) {
        super("USERNAME_TAKEN");
        this.username = username;
        this.errorCode = BaseResponseCode.USERNAME_TAKEN;
    }
}
