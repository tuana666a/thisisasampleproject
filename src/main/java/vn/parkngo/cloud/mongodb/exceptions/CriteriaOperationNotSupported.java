package vn.parkngo.cloud.mongodb.exceptions;

public class CriteriaOperationNotSupported extends QueryException {
    public CriteriaOperationNotSupported(String op) {
        super("criteria operation not supported: " + op);
    }
}
