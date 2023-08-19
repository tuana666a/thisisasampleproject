package vn.parkngo.cloud.backend.utils.exceptions;

import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.exceptions.SafeException;

public class InvalidObjectIdException extends SafeException {
    private final String input;

    public InvalidObjectIdException(String input) {
        super("INVALID_OBJECT_ID");
        this.input = input;
    }

    public String getInput() {
        return input;
    }

    @Override
    public BaseResponse<?> toResponse() {
        return super.toResponse().error(this.input);
    }
}
