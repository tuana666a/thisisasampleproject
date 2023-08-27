package vn.parkngo.cloud.backend.libs.queryresolver.exceptions;

public class SortPatternNotMatchException extends QueryResolverException {
    public SortPatternNotMatchException(String message) {
        super("query pattern not match " + message);
    }
}
