package vn.parkngo.cloud.backend.exceptions;

public class FieldRequiredException extends SafeException {
    private final String fieldName;

    public FieldRequiredException(String fieldName) {
        super(fieldName + " is required");
        this.fieldName = fieldName;
    }
}
