package vn.parkngo.cloud.backend.exceptions;

public class TspLicenseActivatedException extends SafeException {
    public TspLicenseActivatedException(String which) {
        super("tsp license activated: " + which);
    }
}
