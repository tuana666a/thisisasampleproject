package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class NeedPermissionException extends SafeException {
    public NeedPermissionException(String message) {
        super(message);
    }
}
