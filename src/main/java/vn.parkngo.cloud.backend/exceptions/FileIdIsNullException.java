package vn.parkngo.cloud.backend.exceptions;

public class FileIdIsNullException extends SafeException {

    public FileIdIsNullException() {
        super("FILE_ID_IS_NULL");
    }
}
