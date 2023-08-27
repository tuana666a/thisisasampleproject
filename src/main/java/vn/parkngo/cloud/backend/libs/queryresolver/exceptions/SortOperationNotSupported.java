package vn.parkngo.cloud.backend.libs.queryresolver.exceptions;

public class SortOperationNotSupported extends QueryResolverException {
    public SortOperationNotSupported(String message) {
        super("sort operation not supported: " + message);
    }
}
