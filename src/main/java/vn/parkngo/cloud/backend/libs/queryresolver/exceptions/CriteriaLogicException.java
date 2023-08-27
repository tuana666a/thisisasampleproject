package vn.parkngo.cloud.backend.libs.queryresolver.exceptions;

public class CriteriaLogicException extends QueryResolverException {
    public CriteriaLogicException(String message) {
        super("criteria logic error: " + message);
    }
}
