package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.payloads.BaseResponse;

@Getter
public class SafeException extends Exception {
    protected Integer errorCode;
    protected Object data;

    public SafeException(String message) {
        super(message);
    }

    public final BaseResponse<?> toResponse() {
        return BaseResponse.failed(this.data).code(this.errorCode).message(this.getMessage());
    }
}
