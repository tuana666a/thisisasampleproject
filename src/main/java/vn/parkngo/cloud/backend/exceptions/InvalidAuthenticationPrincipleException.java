package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class InvalidAuthenticationPrincipleException extends SafeException {
    private final String input;

    public InvalidAuthenticationPrincipleException(String input) {
        super("INVALID_AUTHENTICATION_PRINCIPLE");
        this.input = input;
    }
}
