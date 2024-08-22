package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class InvalidObjectIdException extends SafeException {
    private final String input;

    public InvalidObjectIdException(String input) {
        super("INVALID_OBJECT_ID");
        this.input = input;
    }
}
