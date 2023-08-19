package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class InvalidFilesLengthException extends SafeException {
    private final int length;

    public InvalidFilesLengthException(int length) {
        super("INVALID_FILES_LENGTH");
        this.length = length;
        this.errorCode = 5001;
    }
}
