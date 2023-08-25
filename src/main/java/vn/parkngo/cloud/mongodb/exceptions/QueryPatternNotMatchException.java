package vn.parkngo.cloud.mongodb.exceptions;

public class QueryPatternNotMatchException extends QueryException {
    public QueryPatternNotMatchException(String message) {
        super("query pattern not match " + message);
    }
}
