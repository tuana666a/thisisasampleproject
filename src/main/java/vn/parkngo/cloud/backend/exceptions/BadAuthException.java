package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class BadAuthException extends SafeException {
    private final String input;

    public BadAuthException(String input) {
        super("INVALID_AUTHENTICATION_PRINCIPLE");
        this.input = input;
    }
}
