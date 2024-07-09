package vn.parkngo.cloud.backend.utils;

public class PasswordUtils {
    public static String hash(String password) {
        return EncodeUtils.sha256().update(password).hex();
    }
}
