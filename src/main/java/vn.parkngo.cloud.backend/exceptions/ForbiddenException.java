package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.payloads.BaseResponse;
import lombok.Getter;

public class ForbiddenException extends SafeException {
    @Getter
    private final String reason;

    public ForbiddenException(String reason) {
        super("FORBIDDEN: " + reason);
        this.reason = reason;
        this.errorCode = 403;
    }

    public ForbiddenException() {
        this(null);
    }

    @Override
    public BaseResponse<?> toResponse() {
        return super.toResponse().error(this.getReason());
    }
}
