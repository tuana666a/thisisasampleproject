package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.payloads.BaseResponse;

public class SafeException extends Exception {
    protected Integer errorCode;

    public SafeException(String message) {
        super(message);
    }

    public BaseResponse<?> toResponse() {
        return BaseResponse.failed().code(this.errorCode).message(this.getMessage());
    }

    public Integer getErrorCode() {
        return errorCode;
    }
}
