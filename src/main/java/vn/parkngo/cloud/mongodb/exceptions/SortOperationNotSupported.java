package vn.parkngo.cloud.mongodb.exceptions;

public class SortOperationNotSupported extends QueryException {
    public SortOperationNotSupported(String message) {
        super("sort operation not supported: " + message);
    }
}
