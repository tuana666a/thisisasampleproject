package vn.parkngo.cloud.mongodb.exceptions;

public class CriteriaLogicException extends QueryException {
    public CriteriaLogicException(String message) {
        super("criteria logic error: " + message);
    }
}
