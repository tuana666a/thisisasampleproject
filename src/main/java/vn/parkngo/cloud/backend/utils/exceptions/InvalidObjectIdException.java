package vn.parkngo.cloud.backend.utils.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.payloads.BaseResponse;

@Getter
public class InvalidObjectIdException extends SafeException {
    private final String input;

    public InvalidObjectIdException(String input) {
        super("INVALID_OBJECT_ID");
        this.input = input;
    }

    @Override
    public BaseResponse<?> toResponse() {
        return super.toResponse().error(this.input);
    }
}
