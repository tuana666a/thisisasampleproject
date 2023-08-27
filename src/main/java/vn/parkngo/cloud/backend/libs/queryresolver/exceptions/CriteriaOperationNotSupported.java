package vn.parkngo.cloud.backend.libs.queryresolver.exceptions;

public class CriteriaOperationNotSupported extends QueryResolverException {
    public CriteriaOperationNotSupported(String op) {
        super("criteria operation not supported: " + op);
    }
}
