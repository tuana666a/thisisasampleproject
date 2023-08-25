package vn.parkngo.cloud.backend.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncodeUtils {
    private MessageDigest messageDigest;

    public static EncodeUtils sha256() {
        try {
            return new EncodeUtils().algorithm("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public EncodeUtils algorithm(String algorithm) throws NoSuchAlgorithmException {
        this.messageDigest = MessageDigest.getInstance(algorithm);
        return this;
    }

    public EncodeUtils update(String input) {
        this.messageDigest.update(input.getBytes());
        return this;
    }

    public String hex() {
        return this.bytesToHex(this.messageDigest.digest());
    }

    public String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));
        }
        return result.toString();
    }
}
