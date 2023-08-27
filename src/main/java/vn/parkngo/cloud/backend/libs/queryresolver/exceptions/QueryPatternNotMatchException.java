package vn.parkngo.cloud.backend.libs.queryresolver.exceptions;

public class QueryPatternNotMatchException extends QueryResolverException {
    public QueryPatternNotMatchException(String message) {
        super("query pattern not match " + message);
    }
}
