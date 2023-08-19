package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class NoFileUploadException extends SafeException {
    private final String fileName;

    public NoFileUploadException(String fontFaceFile) {
        super("NO_FILE_UPLOAD");
        this.fileName = fontFaceFile;
        this.errorCode = 5004;
    }
}
