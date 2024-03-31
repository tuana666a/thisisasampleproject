package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class ForbiddenException extends SafeException {
    private final String reason;

    public ForbiddenException(String reason) {
        super("FORBIDDEN: " + reason);
        this.reason = reason;
        this.errorCode = 403;
    }
}
