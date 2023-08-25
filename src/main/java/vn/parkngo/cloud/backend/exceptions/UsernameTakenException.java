package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class UsernameTakenException extends SafeException {
    private final String username;

    public UsernameTakenException(String username) {
        super("USERNAME_TAKEN");
        this.username = username;
        this.errorCode = BaseResponseCode.USERNAME_TAKEN;
    }
}
