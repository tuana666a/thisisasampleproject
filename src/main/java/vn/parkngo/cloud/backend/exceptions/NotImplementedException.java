package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class NotImplementedException extends SafeException {
    private final Object data;

    public NotImplementedException(Object data) {
        super("NOT_IMPLEMENTED");
        this.data = data;
        this.errorCode = 5006;
    }

    public NotImplementedException() {
        super("NOT_IMPLEMENTED");
        this.data = null;
        this.errorCode = 5006;
    }
}
