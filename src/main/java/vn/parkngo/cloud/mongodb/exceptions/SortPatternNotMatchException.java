package vn.parkngo.cloud.mongodb.exceptions;

public class SortPatternNotMatchException extends QueryException {
    public SortPatternNotMatchException(String message) {
        super("query pattern not match " + message);
    }
}
